# Wiki update for the v1.0.0 closeout

GitHub Wiki uses a separate Git repository. Merging this documentation PR does **not** publish the Wiki changes. Review the [proposed Home page](Home.md) and the [five-page patch](v1.0.0-closeout.patch) together with the repository guides, then apply the Wiki patch after the PR is approved and merged.

Wiki baseline: `51082b9421fa1b6f2ffeb2b390958c8046ed5d0f` (6 December 2026). The patch makes these changes:

| Page | Change |
| --- | --- |
| Home | Link v1.0.0 downloads/current guides, final acceptance, Sprint 5 closeout, architecture additions and test-build procedures. Correct the Nov 9, 19 and 21 meeting-page URLs and keep the dated navigation. |
| V3 architecture (5 December) | Add a dated status banner and final-evidence link. Preserve the v0.5.1 source links, diagrams and original test results. |
| v0.5.1 Player Guide | Label the page historical and link the current repository Player Guide. |
| v0.4.0-rc1 Launcher Guide | Update only the current-guide banner; retain the historical RC instructions. |
| Currency usage guide (14 November) | Label its old repository/Endless instructions historical and link current guides. |

The current Player Guide and v1.0.0 architecture addition live in `docs/`, so further corrections can use ordinary PR review without duplicating their text in the Wiki. The proposed Home links to `main`; new links resolve after this PR merges. `Home.md` here is a review copy, not an automatic synchronization source.

## Apply after merge

Use a new temporary bare clone of `https://github.com/ogaji/Invaders-SDP-24592.wiki.git`. Some existing page names contain colons, so a Windows working-tree checkout fails; a bare repository and an index-only patch avoid changing those names.

The following PowerShell preparation is local only. Replace the example paths with the fresh bare clone and the patch in the merged repository checkout. Stop on any error.

```powershell
git clone --bare https://github.com/ogaji/Invaders-SDP-24592.wiki.git C:/path/wiki-closeout.git
if ($LASTEXITCODE -ne 0) { throw 'Wiki clone failed' }
$wikiGit = 'C:/path/wiki-closeout.git'
$wikiPatch = 'C:/path/Invaders-SDP-24592/docs/wiki/v1.0.0-closeout.patch'
$wikiBase = (git --git-dir=$wikiGit rev-parse HEAD).Trim()
if ($LASTEXITCODE -ne 0 -or $wikiBase -ne '51082b9421fa1b6f2ffeb2b390958c8046ed5d0f') {
    throw 'Wiki changed: rebase and review the patch before applying it'
}
git --git-dir=$wikiGit -c core.protectNTFS=false read-tree $wikiBase
if ($LASTEXITCODE -ne 0) { throw 'Index initialization failed' }
git --git-dir=$wikiGit -c core.protectNTFS=false apply --cached --unidiff-zero --check $wikiPatch
if ($LASTEXITCODE -ne 0) { throw 'Patch check failed' }
git --git-dir=$wikiGit -c core.protectNTFS=false apply --cached --unidiff-zero $wikiPatch
if ($LASTEXITCODE -ne 0) { throw 'Patch application failed' }
git --git-dir=$wikiGit diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Whitespace check failed' }
git --git-dir=$wikiGit diff --cached --stat
git --git-dir=$wikiGit diff --cached
```

The command-scoped `core.protectNTFS=false` permits the existing names in the index; no files are checked out. Do not use it to extract those paths into a Windows worktree. The patch uses zero context so unchanged Markdown hard-break spaces are not introduced as trailing whitespace in the patch file; the exact baseline check above is required. Confirm that only the five listed pages changed and that the staged Home matches the review copy.

After the main PR has merged and the Wiki diff has been reviewed, a maintainer can create a Wiki commit from the staged tree with `git write-tree` and `git commit-tree -p <verified Wiki base>`, then push that commit to the Wiki's current default branch with a normal fast-forward push. Include the merged PR link in its commit message. Recheck the remote head before publishing; do not force-push over another editor's work.

Finally open the live Home, current-guide links and the four historical banners. Check the existing V3 Mermaid diagrams and the new diagram in `docs/RELEASE_1.0.0.md` in GitHub's rendered view. Keep publication confirmation in the PR; a successful local patch check alone is not evidence that the live Wiki was updated.
