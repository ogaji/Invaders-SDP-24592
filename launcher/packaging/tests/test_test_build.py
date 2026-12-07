import copy
import hashlib
import importlib.util
import io
import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from zipfile import ZipFile


spec = importlib.util.spec_from_file_location("test_build", Path(__file__).parents[1] / "test_build.py")
tool = importlib.util.module_from_spec(spec)
spec.loader.exec_module(tool)


class TestBuildTest(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.directory = Path(self.temporary.name)
        previous = Path.cwd()
        os.chdir(self.directory)
        self.addCleanup(os.chdir, previous)
        self.git("init", "--initial-branch=main")
        self.git("config", "user.name", "Test")
        self.git("config", "user.email", "test@example.invalid")
        self.git("config", "commit.gpgsign", "false")
        self.base = self.commit("base.txt")
        self.git("update-ref", "refs/remotes/origin/main", self.base)
        self.first = self.commit("first.txt")
        self.git("checkout", "--detach", self.base)
        self.second = self.commit("second.txt")
        self.git("checkout", "--detach", self.first)
        self.env = {"GITHUB_EVENT_NAME": "workflow_dispatch", "GITHUB_REPOSITORY": "test/game",
                    "GITHUB_SHA": self.first, "GITHUB_REF": "refs/heads/test-branch",
                    "GITHUB_RUN_ID": "123", "GITHUB_RUN_ATTEMPT": "1"}
        self.prs = {73: self.pr(self.first), 74: self.pr(self.second)}

    def git(self, *args):
        return subprocess.check_output(["git", *args], stderr=subprocess.DEVNULL,
                                       text=True, encoding="utf-8").strip()

    def commit(self, filename):
        Path(filename).write_text(filename, encoding="utf-8")
        self.git("add", filename)
        self.git("commit", "-m", filename)
        return self.git("rev-parse", "HEAD")

    def pr(self, commit):
        return {"state": "open", "merged": False, "draft": True,
                "head": {"sha": commit, "repo": {"full_name": "test/game"}},
                "base": {"sha": self.base, "ref": "main", "repo": {"full_name": "test/game"}}}

    def fetch(self, repository, number):
        self.assertEqual("test/game", repository)
        return self.prs[number]

    def metadata(self, numbers=None):
        return tool.prepare(self.env, numbers or [73], self.fetch)

    def jar(self, values):
        output = io.BytesIO()
        with ZipFile(output, "w") as jar:
            jar.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n" + "".join(
                f"{key}: {value}\r\n" for key, value in values.items()) + "\r\n")
        return output.getvalue()

    def distribution(self, version, game_version=None, launcher_main="launcher.Bootstrap", omit=None, extra=None):
        source = self.directory / "distributions"
        source.mkdir(exist_ok=True)
        entries = {"Launch.bat": b"windows", "Launch.command": b"macos", "launch.sh": b"linux",
                   "space-invaders-launcher.jar": self.jar({"Main-Class": launcher_main,
                       "Implementation-Version": version, "Launcher-Protocol": "1", "Launcher-Java": "17"}),
                   f"lib/space-invaders-{version}.jar": self.jar({"Main-Class": "engine.Core",
                       "Implementation-Version": game_version or version})}
        if omit:
            del entries[omit]
        with ZipFile(source / f"space-invaders-{version}.zip", "w") as archive:
            for name, data in entries.items():
                archive.writestr(f"space-invaders-{version}/{name}", data)
            if extra:
                archive.writestr(extra, "unexpected")
        return source

    def test_pr_input_rejects_empty_duplicate_and_shell_like_values(self):
        self.assertEqual([73, 74], tool.parse_prs("73, 74"))
        for value in ("", "0", "73,73", "73;echo bad", "$(whoami)", "1,2,3,4,5,6", "73,", "-1"):
            with self.subTest(value=value), self.assertRaises(ValueError):
                tool.parse_prs(value)

    def test_single_draft_pr_records_the_exact_head_base_and_run(self):
        metadata = self.metadata()
        self.assertEqual(self.first, metadata["source_commit"])
        self.assertEqual(self.base, metadata["base_commit"])
        self.assertTrue(metadata["pull_requests"][0]["draft"])
        self.assertEqual("main-" + self.first[:12], metadata["version"])
        self.assertEqual("123", metadata["run_id"])

    def test_wrong_checkout_or_non_manual_event_is_rejected(self):
        for changes in ({"GITHUB_SHA": self.second}, {"GITHUB_SHA": "not-a-sha"},
                        {"GITHUB_EVENT_NAME": "pull_request"}):
            with self.subTest(changes=changes), self.assertRaises(ValueError):
                tool.prepare(dict(self.env, **changes), [73], self.fetch)

    def test_a_single_pr_cannot_hide_additional_commits(self):
        self.env["GITHUB_SHA"] = self.commit("extra.txt")
        with self.assertRaisesRegex(ValueError, "current head branch"):
            self.metadata()

    def test_combined_source_must_include_every_recorded_head(self):
        with self.assertRaisesRegex(ValueError, "does not contain"):
            self.metadata([73, 74])
        self.git("merge", "--no-ff", self.second, "-m", "combine")
        self.env["GITHUB_SHA"] = self.git("rev-parse", "HEAD")
        metadata = self.metadata([73, 74])
        self.assertEqual([self.first, self.second], [p["head_commit"] for p in metadata["pull_requests"]])
        self.assertEqual(self.base, metadata["base_commit"])

    def test_closed_forked_or_other_base_prs_are_rejected(self):
        original = copy.deepcopy(self.prs[73])
        for mode in ("closed", "fork", "base"):
            self.prs[73] = copy.deepcopy(original)
            if mode == "closed":
                self.prs[73]["state"] = "closed"
            elif mode == "fork":
                self.prs[73]["head"]["repo"]["full_name"] = "someone/fork"
            else:
                self.prs[73]["base"]["ref"] = "other"
            with self.subTest(mode=mode), self.assertRaises(ValueError):
                self.metadata()

    def test_package_contains_checksum_identity_and_usable_instructions(self):
        metadata = self.metadata()
        source = self.distribution(metadata["version"])
        output = self.directory / "output"
        result = tool.package(metadata, self.env, source, output, self.fetch)
        archive = output / result["package"]["filename"]
        digest = hashlib.sha256(archive.read_bytes()).hexdigest()
        self.assertEqual(digest, result["package"]["sha256"])
        self.assertEqual(f"{digest}  {archive.name}\n", (output / (archive.name + ".sha256")).read_text())
        self.assertEqual(result, json.loads((output / "build-info.json").read_text()))
        guide = (output / "TESTING.md").read_text()
        self.assertIn(self.first, guide)
        self.assertIn("--offline --data-dir", guide)
        self.assertIn("does not isolate", guide)
        self.assertIn("debug-assisted", guide)
        self.assertEqual(4, len(list(output.iterdir())))

    def test_pr_updated_during_checks_prevents_package_publication(self):
        metadata = self.metadata()
        source = self.distribution(metadata["version"])
        self.prs[73]["head"]["sha"] = self.second
        output = self.directory / "output"
        with self.assertRaisesRegex(ValueError, "changed during"):
            tool.package(metadata, self.env, source, output, self.fetch)
        self.assertFalse(output.exists())

    def test_another_run_or_attempt_cannot_supply_metadata(self):
        metadata = self.metadata()
        for field in ("run_id", "run_attempt", "source_commit", "version"):
            changed = dict(metadata, **{field: "different"})
            with self.subTest(field=field), self.assertRaisesRegex(ValueError, "another revision"):
                tool.verify_request(changed, self.env, self.fetch)

    def test_wrong_version_or_launcher_contract_is_rejected_before_output(self):
        metadata = self.metadata()
        for kwargs in ({"game_version": "0.5.1"}, {"launcher_main": "launcher.Launcher"}):
            source = self.distribution(metadata["version"], **kwargs)
            output = self.directory / "output"
            with self.subTest(kwargs=kwargs), self.assertRaisesRegex(ValueError, "does not match"):
                tool.package(metadata, self.env, source, output, self.fetch)
            self.assertFalse(output.exists())

    def test_incomplete_or_unsafe_archives_are_rejected_before_output(self):
        metadata = self.metadata()
        for kwargs in ({"omit": "Launch.bat"}, {"extra": "../escape"},
                       {"extra": f"space-invaders-{metadata['version']}/../escape"},
                       {"extra": f"space-invaders-{metadata['version']}/lib/extra.jar"}):
            source = self.distribution(metadata["version"], **kwargs)
            output = self.directory / "output"
            with self.subTest(kwargs=kwargs), self.assertRaises(ValueError):
                tool.package(metadata, self.env, source, output, self.fetch)
            self.assertFalse(output.exists())

    def test_existing_output_is_preserved(self):
        metadata = self.metadata()
        source = self.distribution(metadata["version"])
        output = self.directory / "output"
        output.mkdir()
        (output / "keep.txt").write_text("keep")
        with self.assertRaisesRegex(ValueError, "already exists"):
            tool.package(metadata, self.env, source, output, self.fetch)
        self.assertEqual("keep", (output / "keep.txt").read_text())


if __name__ == "__main__":
    unittest.main()
