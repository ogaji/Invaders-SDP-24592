const assert = require('node:assert/strict');
const { execFileSync } = require('node:child_process');
const { mkdtempSync, realpathSync, rmSync } = require('node:fs');
const { tmpdir } = require('node:os');
const { dirname, join } = require('node:path');
const { test } = require('node:test');
const { aiTrailers, checkAttribution } = require('./check-commit-attribution.cjs');

test('recognizes AI trailers while preserving human co-authors', () => {
  const message = [
    'Co-authored-by: Junie <junie@jetbrains.com>',
    'co-AUTHORED-by: Claude Opus 5.5 <NOREPLY@ANTHROPIC.COM>',
    'Co-authored-by: Codex <codex@openai.com>',
    'Co-authored-by: GitHub Copilot <123+copilot[bot]@users.noreply.github.com>',
    'Co-authored-by: tuugy-rvn <tuugy@hanyang.ac.kr>',
    'Co-authored-by: Claude Martin <claude.martin@example.com>',
    'Co-authored-by: Dependabot <49699333+dependabot[bot]@users.noreply.github.com>',
  ].join('\r\n');
  assert.equal(aiTrailers(message).length, 4);
  assert.deepEqual(aiTrailers('docs: explain AI Co-authored-by trailers'), []);
});

test('checks incoming Git history and PR text without rejecting old attribution', (t) => {
  const fixtureRoot = realpathSync(tmpdir());
  const cwd = mkdtempSync(join(fixtureRoot, 'commit-attribution-'));
  assert.equal(dirname(realpathSync(cwd)), fixtureRoot);
  t.after(() => rmSync(cwd, { recursive: true, force: true }));
  const git = (...args) => execFileSync('git', args, { cwd, encoding: 'utf8' }).trim();
  git('init', '-q');
  git('config', 'user.name', 'Test Developer');
  git('config', 'user.email', 'developer@example.com');
  git('config', 'commit.gpgsign', 'false');
  const commit = (message) => {
    git('-c', 'core.hooksPath=', 'commit', '--allow-empty', '-q', '-m', message);
    return git('rev-parse', 'HEAD');
  };
  const old = commit('old work\n\nCo-authored-by: Junie <junie@jetbrains.com>');
  const human = commit('new work\n\nCo-authored-by: tuugy-rvn <tuugy@hanyang.ac.kr>');
  const event = (base, head, body = '') => ({ pull_request: { base: { sha: base }, head: { sha: head }, body } });

  assert.deepEqual(checkAttribution(event(old, human), cwd), { checked: 1, violations: [] });
  assert.deepEqual(checkAttribution({ before: old, after: human }, cwd), { checked: 1, violations: [] });
  assert.deepEqual(checkAttribution({}, cwd), { checked: 1, violations: [] });
  assert.deepEqual(checkAttribution({}, cwd, [human, human]), { checked: 0, violations: [] });
  assert.deepEqual(checkAttribution({ before: '0'.repeat(40), after: human }, cwd), { checked: 1, violations: [] });

  const bad = commit('new AI attribution\n\nCo-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>');
  const cleanTip = commit('follow-up without attribution');
  assert.deepEqual(checkAttribution(event(old, cleanTip), cwd), {
    checked: 3, violations: [`commit ${bad.slice(0, 12)}`],
  });
  assert.deepEqual(checkAttribution(event(old, human, 'Summary\n\nCo-authored-by: Junie <junie@jetbrains.com>'), cwd), {
    checked: 1, violations: ['pull request description'],
  });
  assert.throws(() => checkAttribution(event('missing-base', human), cwd));
});
