// CI-HYBRID-01: PR jobs must remain read-only and OCI publishing is develop-only.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const ci = fs.readFileSync('.github/workflows/release.yml', 'utf8');
const dispatcher = fs.readFileSync('.github/workflows/dispatch-dev-docker.yml', 'utf8');
const trigger = ci.split(/\n(?=concurrency:)/)[0];

assert.ok(ci.includes('name: Gameplay CI (trusted develop build)'));
assert.ok(trigger.includes('  pull_request:\n    branches: [develop]'));
assert.ok(trigger.includes('  push:\n    branches: [develop]'));
for (const bad of ['  workflow_dispatch:', '  repository_dispatch:', '  pull_request_target:', '  workflow_run:']) {
  assert.ok(!trigger.includes(bad), 'forbidden trigger: ' + bad);
}
assert.ok(ci.includes('permissions:\n  contents: read'));
assert.ok(ci.includes('  publish-gameplay:\n    needs: [changes, build]'));
assert.ok(ci.includes("github.event_name == 'push' &&\n      github.ref == 'refs/heads/develop'"));
assert.ok(ci.includes('    permissions:\n      contents: read\n      packages: write'));
assert.ok(ci.includes('actions/upload-artifact@v4'));
assert.ok(ci.includes('actions/download-artifact@v4'));
assert.ok(ci.includes('Publish immutable trusted Gameplay OCI digest'));
assert.ok(ci.includes('Verify packaged classes and resources'));
assert.ok(ci.includes('runs-on: ubuntu-latest'));
assert.ok(ci.includes('runs-on: windows-latest'));
for (const bad of ['secrets.', 'RE_VOLUTION_DOCKER', 'gh api', 'gh release create', 'pull_request_target:']) {
  assert.ok(!ci.includes(bad), 'forbidden PR workflow side effect: ' + bad);
}
assert.ok(dispatcher.includes("workflows: ['Gameplay CI (trusted develop build)']"));
assert.ok(dispatcher.includes("github.event.workflow_run.event == 'push'"));
assert.ok(dispatcher.includes("github.event.workflow_run.head_branch == 'develop'"));
assert.ok(dispatcher.includes("github.event.workflow_run.head_repository.full_name == github.repository"));
assert.ok(!dispatcher.includes("head_branch != 'main'"));
console.log('CI-HYBRID-01: PR read-only, OCI develop-only, dispatch trusted develop-only');
