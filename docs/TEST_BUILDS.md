# Sharing a build before merge

Use this optional workflow when a tester needs an unmerged change without checking out source or building locally. The repository owner (`ogaji`) maintains the workflow; contributors with permission to run repository Actions can request a build. It does not replace PR review, merge checks, or the [release process](RELEASING.md).

## Request a single-PR build

1. Push the PR branch with the workflow and tooling merged in [PR #76](https://github.com/ogaji/Invaders-SDP-24592/pull/76). Older branches must incorporate that version of `main`. Draft PRs are supported.
2. Open **Actions → Java 17 Gradle build → Run workflow**. Select the PR branch, enable **share_test_build**, and enter its number in **pull_requests**.
3. Wait for the revision check, all three Java 17 build jobs, all four native-package checks, and **Share test build**. The selected commit must be the PR's current head. A changed or closed PR stops publication; update the branch and request a fresh run.
4. Copy the download link, build ID, and workflow URL from the job summary into the requesting issue or PR. Add the specific test cases and requested reporting date.

The equivalent GitHub CLI command is:

```bash
gh workflow run ci.yml --ref PR_BRANCH -f share_test_build=true -f pull_requests=PR_NUMBER
```

Replace the placeholders with the actual branch and PR number. Ordinary PR runs and manual runs with **share_test_build** disabled upload reports/logs only. Playable test artifacts require this explicit request and successful checks on the selected commit. A failed required job prevents the sharing job from running.

The initial scope is one to five open PRs from this repository, targeting `main`. Fork PRs are not supported. Workflow permissions remain read-only; it does not post comments, create tags or releases, or update the launcher release channel.

## Label intentional failure tests

Leave **expected_failure_test** disabled for normal builds. Enable it only when deliberately submitting an invalid request to check rejection behavior. The Actions run title identifies the purpose before any jobs start:

| Manual request | Run-title prefix |
| --- | --- |
| Intentional rejection test (`expected_failure_test=true`) | `[EXPECTED FAILURE TEST]` |
| Normal shared build (`share_test_build=true`) | `[TEST BUILD]` |
| Other manual CI run | `[MANUAL CI]` |

Each title also includes the selected branch and requested PR numbers. Ordinary PR and push runs keep their usual titles. For example, to deliberately test a branch/PR mismatch:

```bash
gh workflow run ci.yml --ref PR_BRANCH -f share_test_build=true -f pull_requests=WRONG_PR_NUMBER -f expected_failure_test=true
```

The label does not cause a failure, suppress errors, or turn a failed check into a pass. The run can still send a failure notification; inspect the failed step to confirm the intended rejection, and investigate any unrelated error. Record the run link and confirm no playable artifact was published. Existing runs retain their original titles; use a fresh dispatch when checking a changed workflow.

## Test several PRs together

Prepare a temporary integration branch containing each current PR head, resolve conflicts, and push it. Select that branch when running the workflow and enter every included PR number, separated by commas.

The workflow does not merge branches. It verifies that every listed head is an ancestor of the selected commit, then runs the complete checks against that combined commit. List all included PRs: ancestry validation cannot infer a PR number omitted by the requester. Metadata records the full combined commit, its merge base with `main`, the observed `main` revision, each PR head, and the workflow run and attempt.

Each original PR still needs its own review. If a PR changes, update the integration branch and request another build. Earlier results remain evidence for their recorded revisions only; a successful combined test does not approve the individual PRs.

## Download and launch

The tester needs a GitHub account with read access to the repository and Java 17 or later. Download the `test-<full commit SHA>-<run ID>-<attempt>` artifact and extract it. It contains:

- `space-invaders-main-<short SHA>.zip`: the game, launcher, and platform scripts.
- The ZIP's `.sha256` checksum.
- `build-info.json`: source, PR revisions, workflow identity, and ZIP/game/launcher hashes.
- `TESTING.md`: checksum commands, launch instructions, and the reporting checklist.

Follow `TESTING.md` to verify and extract the inner game ZIP. The `main-` version prefix reuses the launcher's development-build pinning: it selects the bundled launcher and game even with another release cached. The prefix does not mean this commit has merged into `main`. Native launcher-only packages follow the published release channel, so they cannot identify the unmerged game revision being tested.

Keep test data in a separate directory. Where available, **Test / Debug** isolates assisted runs; confirm **TEST MODE** is visible. Normal **Play** still uses home-directory records and Java settings, so `--data-dir` alone does not isolate everything. Use a separate OS user/profile for normal-play checks that must preserve existing records and settings.

Artifacts expire seven days after upload. Request a fresh workflow run after expiry or after changing a PR. Metadata belongs to one run attempt; rerunning only failed jobs cannot reuse another attempt's metadata.

## Record feedback and completed rollout

Report in the requesting issue or PR. Include the build ID and workflow link, OS/architecture, Java version, steps, expected and actual results, and relevant logs or screenshots. For gameplay, also record the ship, difficulty, upgrades, loadout, starting lives, and whether the setup was debug-assisted. Preserve earlier release results separately. Startup checks do not establish game balance or completion rates.

The workflow merged in [PR #76](https://github.com/ogaji/Invaders-SDP-24592/pull/76) on 7 December 2026. [#75](https://github.com/ogaji/Invaders-SDP-24592/issues/75) is closed and [SCRUM-65](https://hancode.atlassian.net/browse/SCRUM-65) is Done. The [single-PR and combined pilots](https://github.com/ogaji/Invaders-SDP-24592/issues/75#issuecomment-7471923478) record package checks and a deliberate mismatch rejected without publishing an artifact. The later [downloaded combined-build report](https://github.com/ogaji/Invaders-SDP-24592/issues/75#issuecomment-7479666495) records an actual Windows title/menu launch and normal close by SEYUN OH, with stable-cache preservation. That report is a package-launch smoke check, not a Campaign playthrough or an independent teammate test.

The initial pilot artifacts have seven-day retention and expire on 14 December 2026. Retain their report links as evidence; request a fresh artifact for a new PR revision or after expiry.

The packaging helper uses the Python standard library. Run its regression checks with Python 3.13 and Git available:

```bash
python -m unittest discover -s launcher/packaging/tests -p "test_*.py" -v
```

These exercise real temporary Git histories, PR identity and freshness, combined ancestry, run/attempt separation, ZIP contents and manifest checks, checksums, and output preservation. CI runs them on Windows, Linux, and macOS alongside the existing game and launcher checks.
