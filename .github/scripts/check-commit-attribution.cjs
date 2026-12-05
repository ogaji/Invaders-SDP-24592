#!/usr/bin/env node
// Check only incoming commits; existing attribution on main is grandfathered in.
const { execFileSync } = require('node:child_process');
const { readFileSync } = require('node:fs');

const aiEmails = new Set([
  'junie@jetbrains.com',
  'noreply@anthropic.com',
  'claude@anthropic.com',
  'claude-code@anthropic.com',
  'codex@openai.com',
  'cursoragent@cursor.com',
]);
const aiBotEmail = /^(?:\d+\+)?(?:claude|codex|cursor|copilot|github-copilot|gemini-code-assist)(?:\[bot\])?@users\.noreply\.github\.com$/i;
const aiDisplayName = /^(?:Claude (?:Code|Opus|Sonnet|Haiku)|OpenAI Codex|GitHub Copilot|Cursor Agent|Gemini (?:CLI|Code Assist)|Junie (?:AI|Agent))(?:\s|$)/i;

function aiTrailers(message) {
  return message.split(/\r?\n/).filter((line) => {
    const trailer = /^\s*Co-authored-by\s*:\s*(.*?)\s*<([^<>]+)>\s*$/i.exec(line);
    return trailer && (aiEmails.has(trailer[2].toLowerCase())
      || aiBotEmail.test(trailer[2]) || aiDisplayName.test(trailer[1]));
  });
}

function git(args, cwd) {
  return execFileSync('git', args, { cwd, encoding: 'utf8', stdio: 'pipe' }).trim();
}

function commitsToCheck(event, cwd, range) {
  const resolve = (ref) => git(['rev-parse', '--verify', '--end-of-options', `${ref}^{commit}`], cwd);
  if (range.length !== 0 && range.length !== 2) {
    throw new Error('Usage: node check-commit-attribution.cjs [base head]');
  }
  let base;
  let head;
  if (range.length === 2) {
    [base, head] = range;
  } else if (event.pull_request) {
    base = event.pull_request.base.sha;
    head = event.pull_request.head.sha;
  } else if (event.before && event.after) {
    base = event.before;
    head = event.after;
  }
  // Manual runs and a branch's first push inspect the tip, not all old history.
  if (!base || /^0+$/.test(base)) {
    return [resolve(head || 'HEAD')];
  }
  const commits = git(['rev-list', `${resolve(base)}..${resolve(head)}`], cwd);
  return commits ? commits.split(/\r?\n/) : [];
}

function checkAttribution(event, cwd, range = []) {
  const commits = commitsToCheck(event, cwd, range);
  const violations = [];
  for (const commit of commits) {
    const message = git(['show', '-s', '--format=%B', commit], cwd);
    if (aiTrailers(message).length) violations.push(`commit ${commit.slice(0, 12)}`);
  }
  // PR descriptions can become the body of the squash-merge commit.
  if (event.pull_request && aiTrailers(event.pull_request.body || '').length) {
    violations.push('pull request description');
  }
  return { checked: commits.length, violations };
}

if (require.main === module) {
  try {
    const event = process.env.GITHUB_EVENT_PATH
      ? JSON.parse(readFileSync(process.env.GITHUB_EVENT_PATH, 'utf8')) : {};
    const result = checkAttribution(event, process.cwd(), process.argv.slice(2));
    if (result.violations.length) {
      console.error(`AI co-author attribution found in: ${result.violations.join(', ')}.`);
      console.error('Remove the AI Co-authored-by line from the affected PR commits or description.');
      console.error('Keep human co-authors and do not rewrite published main history.');
      process.exitCode = 1;
    } else {
      console.log(`Commit attribution check passed (${result.checked} incoming commits).`);
    }
  } catch (error) {
    console.error(`Commit attribution check failed: ${error.message}`);
    process.exitCode = 1;
  }
}

module.exports = { aiTrailers, checkAttribution };
