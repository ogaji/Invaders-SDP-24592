"""Prepare and package manually requested development builds. Standard library only."""

import argparse
from datetime import datetime, timezone
import hashlib
import io
import json
import os
from pathlib import Path, PurePosixPath
import re
import shutil
import subprocess
import sys
from urllib.error import HTTPError
from urllib.request import Request, urlopen
from zipfile import ZipFile


SHA = re.compile(r"[0-9a-f]{40}")
REQUEST_FILE = Path("build/test-build-request.json")
DOWNLOADED_REQUEST = Path("build/test-build-metadata/test-build-request.json")
OUTPUT = Path("build/test-build")


def git(*args):
    return subprocess.check_output(["git", *args], text=True, encoding="utf-8").strip()


def includes_commit(commit, source):
    return subprocess.run(
        ["git", "merge-base", "--is-ancestor", commit, source],
        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
    ).returncode == 0


def parse_prs(value):
    parts = [part.strip() for part in value.split(",")]
    if not 1 <= len(parts) <= 5 or any(not re.fullmatch(r"[1-9][0-9]{0,8}", p) for p in parts):
        raise ValueError("Provide one to five PR numbers, separated by commas.")
    numbers = [int(part) for part in parts]
    if len(numbers) != len(set(numbers)):
        raise ValueError("PR numbers must not be repeated.")
    return numbers


def context(env):
    if env.get("GITHUB_EVENT_NAME") != "workflow_dispatch":
        raise ValueError("Test builds must be requested manually.")
    repository, commit = env["GITHUB_REPOSITORY"], env["GITHUB_SHA"]
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", repository) or not SHA.fullmatch(commit):
        raise ValueError("Invalid repository or source commit.")
    if git("rev-parse", "HEAD") != commit:
        raise ValueError("The checkout does not match the requested source commit.")
    if any(not re.fullmatch(r"[1-9][0-9]*", env[k]) for k in ("GITHUB_RUN_ID", "GITHUB_RUN_ATTEMPT")):
        raise ValueError("Invalid workflow run identity.")
    return repository, commit


def fetch_pr(repository, number):
    request = Request(
        f"https://api.github.com/repos/{repository}/pulls/{number}",
        headers={"Authorization": f"Bearer {os.environ['GH_TOKEN']}",
                 "Accept": "application/vnd.github+json", "User-Agent": "invaders-test-build"},
    )
    try:
        with urlopen(request, timeout=30) as response:
            return json.load(response)
    except HTTPError as error:
        raise ValueError(f"Cannot read PR #{number}: GitHub HTTP {error.code}.") from None


def pr_identity(repository, number, data):
    head, base = data["head"], data["base"]
    if data["state"] != "open" or data.get("merged"):
        raise ValueError(f"PR #{number} must be open.")
    if (head.get("repo") or {}).get("full_name") != repository:
        raise ValueError(f"PR #{number}: this initial workflow supports repository branches, not forks.")
    if base["ref"] != "main" or base["repo"]["full_name"] != repository:
        raise ValueError(f"PR #{number} must target this repository's main branch.")
    if not SHA.fullmatch(head["sha"]) or not SHA.fullmatch(base["sha"]):
        raise ValueError(f"PR #{number} has an invalid commit identity.")
    return {"number": number, "url": f"https://github.com/{repository}/pull/{number}",
            "head_commit": head["sha"], "base_commit_at_request": base["sha"],
            "draft": bool(data.get("draft"))}


def prepare(env, numbers, fetch=fetch_pr):
    repository, commit = context(env)
    prs = [pr_identity(repository, n, fetch(repository, n)) for n in numbers]
    if len(prs) == 1 and prs[0]["head_commit"] != commit:
        raise ValueError("For one PR, select its current head branch. For a combined branch, list every included PR.")
    for pr in prs:
        if not includes_commit(pr["head_commit"], commit):
            raise ValueError(f"The selected commit does not contain the current head of PR #{pr['number']}.")
    main = git("rev-parse", "refs/remotes/origin/main")
    base = git("merge-base", commit, main)
    build_id = f"test-{commit}-{env['GITHUB_RUN_ID']}-{env['GITHUB_RUN_ATTEMPT']}"
    return {"schema_version": 1, "build_id": build_id, "repository": repository,
            "source_commit": commit, "source_ref": env["GITHUB_REF"],
            "base_commit": base, "main_commit_at_request": main,
            "version": f"main-{commit[:12]}", "pull_requests": prs,
            "run_id": env["GITHUB_RUN_ID"], "run_attempt": env["GITHUB_RUN_ATTEMPT"],
            "workflow_run": f"https://github.com/{repository}/actions/runs/{env['GITHUB_RUN_ID']}",
            "created_at_utc": datetime.now(timezone.utc).isoformat(), "retention_days": 7}


def verify_request(metadata, env, fetch=fetch_pr):
    repository, commit = context(env)
    expected = (repository, commit, env["GITHUB_RUN_ID"], env["GITHUB_RUN_ATTEMPT"], f"main-{commit[:12]}")
    actual = tuple(metadata[k] for k in ("repository", "source_commit", "run_id", "run_attempt", "version"))
    if metadata.get("schema_version") != 1 or actual != expected:
        raise ValueError("Build metadata belongs to another revision, run or attempt. Start a fresh workflow run.")
    for recorded in metadata["pull_requests"]:
        current = pr_identity(repository, recorded["number"], fetch(repository, recorded["number"]))
        if current["head_commit"] != recorded["head_commit"]:
            raise ValueError(f"PR #{recorded['number']} changed during the run. Update the branch and request a new build.")


def manifest(jar_bytes):
    with ZipFile(io.BytesIO(jar_bytes)) as jar:
        text = jar.read("META-INF/MANIFEST.MF").decode("utf-8")
    text = text.replace("\r\n", "\n").replace("\n ", "")
    return dict(line.split(": ", 1) for line in text.splitlines() if ": " in line)


def verify_zip(path, version):
    root = f"space-invaders-{version}/"
    with ZipFile(path) as archive:
        names = archive.namelist()
        if len(names) != len(set(names)):
            raise ValueError("The ZIP contains duplicate entries.")
        for name in names:
            if not name.startswith(root) or ".." in PurePosixPath(name).parts or "\\" in name:
                raise ValueError("The ZIP contains an entry outside the distribution directory.")
        required = ["Launch.bat", "Launch.command", "launch.sh", "space-invaders-launcher.jar",
                    f"lib/space-invaders-{version}.jar"]
        if any(root + name not in names for name in required):
            raise ValueError("The ZIP must contain the game, launcher and platform scripts.")
        runtime_jars = [n for n in names if n.startswith(root + "lib/") and n.endswith(".jar")]
        if runtime_jars != [root + required[-1]]:
            raise ValueError("The game must remain self-contained.")
        if archive.testzip() is not None:
            raise ValueError("The ZIP failed its integrity check.")
        game = archive.read(root + required[-1])
        launcher = archive.read(root + "space-invaders-launcher.jar")
    for data, attributes in [(game, {"Main-Class": "engine.Core", "Implementation-Version": version}),
                             (launcher, {"Main-Class": "launcher.Bootstrap", "Implementation-Version": version,
                                         "Launcher-Protocol": "1", "Launcher-Java": "17"})]:
        actual = manifest(data)
        if any(actual.get(k) != v for k, v in attributes.items()):
            raise ValueError("A bundled JAR does not match the checked development version or launch contract.")
    return {"game_sha256": hashlib.sha256(game).hexdigest(),
            "launcher_sha256": hashlib.sha256(launcher).hexdigest()}


def instructions(metadata):
    version = metadata["version"]
    prs = ", ".join(f"[#{p['number']}]({p['url']})" for p in metadata["pull_requests"])
    return f"""# Development test build

Build: `{metadata['build_id']}`

Source commit: `{metadata['source_commit']}`

Included PRs: {prs}

Workflow and checks: {metadata['workflow_run']}

This is an unmerged development build for feedback. Its `main-` version prefix tells the
launcher to use the bundled game and launcher; it does not mean the source was merged to main.
Java 17 or later is required. No IDE or local build is needed.

1. Keep `build-info.json`, `TESTING.md` and the `.sha256` file with the downloaded ZIP.
2. Verify the ZIP checksum. On Windows, use `Get-FileHash -Algorithm SHA256 space-invaders-{version}.zip`;
   on Linux use `sha256sum -c space-invaders-{version}.zip.sha256`, or on macOS
   `shasum -a 256 -c space-invaders-{version}.zip.sha256`.
3. Extract the game ZIP and open a terminal inside `space-invaders-{version}`. Run:

```text
java -jar space-invaders-launcher.jar --offline --data-dir ../test-data-{metadata['source_commit'][:12]}-{metadata['run_id']}
```

The full ZIP runs this exact bundled development version, including when a stable game is cached.
Keep each build's test data separate. If this build includes **Test / Debug**, use that option for
isolated assisted runs and confirm the game says **TEST MODE**. Normal **Play** still uses the usual
home-directory records and Java settings: a separate `--data-dir` alone does not isolate those.
Use a separate OS user/profile for normal-play checks that must not affect existing records/settings.
Do not use a launcher-only native package to test this commit; it follows the published release channel.

## Report the result

Post in the issue or PR requesting the test. Include this build ID and workflow link, OS/architecture,
Java version, steps, expected/actual result, and any relevant screenshot or log. For gameplay include
ship, difficulty, upgrades, loadout, starting lives and whether setup was debug-assisted.
Preserve earlier release results and label these results separately. Startup checks do not establish
game balance or completion rates.

Artifacts are retained for seven days from upload. A maintainer can request a new workflow run after
expiry. If any included PR changes, build and test the new revision; the old result still describes
only the recorded commits. A test build does not approve or merge any PR or create a release.
"""


def package(metadata, env, source, output, fetch=fetch_pr):
    verify_request(metadata, env, fetch)
    filename = f"space-invaders-{metadata['version']}.zip"
    source_file = source / filename
    jar_hashes = verify_zip(source_file, metadata["version"])
    if output.exists() and any(output.iterdir()):
        raise ValueError("Test-build output already exists; use a fresh build directory.")
    output.mkdir(parents=True, exist_ok=True)
    target = output / filename
    shutil.copyfile(source_file, target)
    with target.open("rb") as stream:
        digest = hashlib.file_digest(stream, "sha256").hexdigest()
    (output / (filename + ".sha256")).write_text(f"{digest}  {filename}\n", encoding="utf-8")
    result = dict(metadata, package={"filename": filename, "sha256": digest, **jar_hashes})
    (output / "build-info.json").write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    (output / "TESTING.md").write_text(instructions(result), encoding="utf-8")
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("command", choices=["prepare", "package", "summary"])
    command = parser.parse_args().command
    if command == "prepare":
        metadata = prepare(os.environ, parse_prs(os.environ.get("TEST_PULL_REQUESTS", "")))
        REQUEST_FILE.parent.mkdir(parents=True, exist_ok=True)
        REQUEST_FILE.write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
        print(f"Validated {metadata['build_id']} for {len(metadata['pull_requests'])} PR(s).")
    elif command == "package":
        metadata = json.loads(DOWNLOADED_REQUEST.read_text(encoding="utf-8"))
        result = package(metadata, os.environ, Path("build/distributions"), OUTPUT)
        print(f"Verified {result['package']['filename']}: {result['package']['sha256']}")
    else:
        metadata = json.loads((OUTPUT / "build-info.json").read_text(encoding="utf-8"))
        prs = ", ".join(f"[#{p['number']}]({p['url']})" for p in metadata["pull_requests"])
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as summary:
            summary.write(f"## Test build ready\n\n[Download test build]({os.environ['TEST_ARTIFACT_URL']})\n\n"
                          f"Build: `{metadata['build_id']}`\n\nIncluded PRs: {prs}\n\n"
                          f"Source: `{metadata['source_commit']}`\n\n"
                          "Expires seven days after upload. See TESTING.md for setup and reporting.\n\n"
                          "Copy the download link, build ID and workflow URL into the requesting issue/PR.\n")


if __name__ == "__main__":
    try:
        main()
    except (ValueError, KeyError, OSError, subprocess.CalledProcessError) as error:
        print(f"Test build: {error}", file=sys.stderr)
        sys.exit(1)
