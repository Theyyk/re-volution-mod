// CI-HYBRID-01 default-branch admission test; no dispatch or network calls.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const workflow = fs.readFileSync('.github/workflows/dispatch-dev-docker.yml', 'utf8');
const release = fs.readFileSync('.github/workflows/release.yml', 'utf8');
const match = workflow.match(/    if: >-\r?\n([\s\S]*?)    runs-on:/);
assert.ok(match, 'dispatcher must have explicit admission gate');
const expression = match[1].trim();
const repository = 'Theyyk/re-volution-mod';
function accepts(overrides = {}) {
  const run = {conclusion: 'success', event: 'push', head_branch: 'develop',
    head_repository: {full_name: repository}, ...overrides};
  return vm.runInNewContext(expression, {github: {repository, event: {workflow_run: run}}});
}
assert.equal(accepts(), true, 'only trusted develop is eligible');
for (const branch of ['main', 'master', 'stable', 'release', 'v1.3.9',
  'feature/test', 'fix/test', 'develop-copy', 'develop/test', '']) {
  assert.equal(accepts({head_branch: branch}), false, 'denied: ' + branch);
}
for (const conclusion of ['failure', 'cancelled', 'skipped', 'timed_out', null]) {
  assert.equal(accepts({conclusion}), false, 'denied conclusion: ' + conclusion);
}
for (const event of ['pull_request', 'workflow_dispatch', 'release']) {
  assert.equal(accepts({event}), false, 'denied event: ' + event);
}
assert.equal(accepts({head_repository: {full_name: 'fork/re-volution-mod'}}), false);
assert.ok(workflow.includes("workflows: ['Gameplay CI (trusted develop build)']"));
assert.ok(workflow.includes('event_type:"mod-dev-build"'));
assert.ok(!release.includes('      - "**"'), 'legacy branch wildcard must not spend CI');
assert.ok(release.startsWith('name: Gameplay CI (trusted develop build)\n'), 'default workflow identity must match trusted develop');
assert.ok(release.includes('    tags:\n      - "v*"'), 'stable tags retained');
console.log('CI-HYBRID-01: default dispatcher only accepts trusted develop; tag release retained');
