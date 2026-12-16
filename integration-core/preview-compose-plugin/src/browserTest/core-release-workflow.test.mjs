import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync, mkdirSync, mkdtempSync, rmSync, writeFileSync} from 'node:fs';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {spawnSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';

const workflow = readFileSync(new URL('../../../../.github/workflows/publish-preview-plugin.yml', import.meta.url), 'utf8');
const requestWorkflow = readFileSync(new URL('../../../../.github/workflows/request-preview-plugin.yml', import.meta.url), 'utf8');
const release = readFileSync(new URL('../../../../.github/workflows/publish-uikit-compose-release.yml', import.meta.url), 'utf8');
const centralScript = fileURLToPath(new URL('../../../../.github/scripts/compose-central-release.sh', import.meta.url));
const prepareScript = workflow.split('        run: |\n')[1].split('\n  build:')[0]
    .split('\n').map(line => line.startsWith('          ') ? line.slice(10) : line).join('\n');
const sha = 'a'.repeat(40);
const prSha = 'b'.repeat(40);
const deployment = '28570f16-da32-4c14-bd2e-c1acc0782365';

function temporary(run) {
    const directory = mkdtempSync(join(tmpdir(), 'compose-preview-workflow-'));
    try {
        return run(directory);
    } finally {
        rmSync(directory, {recursive: true, force: true});
    }
}

const prepare = (patch = {}, pr = {state: 'OPEN', isCrossRepository: false, headRefOid: prSha}, request = {
    number: '42', sha: prSha, apply: false,
}) => temporary(directory => {
    const output = join(directory, 'output');
    writeFileSync(join(directory, 'gh'), '#!/bin/sh\nprintf "%s\\n" "$MOCK_PR"\n', {mode: 0o755});
    const env = {...process.env, PATH: `${directory}:${process.env.PATH}`, MOCK_PR: JSON.stringify(pr),
        GITHUB_EVENT_NAME: 'push', GITHUB_REF: 'refs/heads/develop', GITHUB_SHA: sha, GITHUB_OUTPUT: output,
        GITHUB_REPOSITORY: 'salute-developers/plasma-android', CLI_VERSION: 'cli-v1.2.3', DEV_ENABLED: 'true',
        PROM_ENABLED: '', PR: request.number, APPLY: String(request.apply), RUNNER_TEMP: directory,
        UPSTREAM_WORKFLOW: '.github/workflows/request-preview-plugin.yml', ...patch};
    if (env.GITHUB_EVENT_NAME === 'workflow_run') {
        const receiver = join(directory, 'compose-preview-request');
        if (env.UPSTREAM_WORKFLOW === '.github/workflows/request-preview-plugin.yml') {
            const pinScript = requestWorkflow.split('        run: |\n')[1].split('\n      - uses:')[0]
                .split('\n').map(line => line.slice(10)).join('\n');
            const pin = spawnSync('bash', ['-e', '-o', 'pipefail', '-c', pinScript], {encoding: 'utf8', env});
            if (pin.status !== 0) return {...pin, values: {}};
            assert.deepEqual(JSON.parse(readFileSync(join(directory, 'request.json'), 'utf8')), {
                number: request.number, sha: pr.headRefOid, apply: request.apply,
            });
        }
        mkdirSync(receiver);
        writeFileSync(join(receiver, 'request.json'), JSON.stringify(request));
    }
    const result = spawnSync('bash', ['-e', '-o', 'pipefail', '-c', prepareScript], {encoding: 'utf8', env});
    return {...result, values: result.status === 0 ? Object.fromEntries(readFileSync(output, 'utf8').trim()
        .split('\n').map(line => line.split('='))) : {}};
});

test('develop publishes the pinned checkout only to dev', () => {
    assert.deepEqual(prepare().values, {
        source: 'develop', sha, channel: 'dev', pull_request: '', apply: 'true', targets: '["dev"]', release_version: '',
    });
    assert.equal(prepare({DEV_ENABLED: ''}).values.targets, '[]');
    assert.notEqual(prepare({CLI_VERSION: ''}).status, 0);
});

test('manual publication pins an open same-repository PR and can only target dev', () => {
    const input = {GITHUB_EVENT_NAME: 'workflow_run', PROM_ENABLED: 'true'};
    assert.deepEqual(prepare(input).values, {
        source: 'pull-request', sha: prSha, channel: 'dev', pull_request: '42', apply: 'false', targets: '["dev"]', release_version: '',
    });
    assert.notEqual(prepare({...input, GITHUB_REF: 'refs/heads/topic'}).status, 0);
    assert.notEqual(prepare(input, {state: 'OPEN', isCrossRepository: true, headRefOid: prSha}).status, 0);
    assert.notEqual(prepare(input, {state: 'CLOSED', isCrossRepository: false, headRefOid: prSha}).status, 0);
    assert.equal(prepare(input, {state: 'OPEN', isCrossRepository: false, headRefOid: sha}).values.sha, prSha);
    assert.doesNotMatch(workflow, /^  workflow_dispatch:/m);
    assert.match(workflow, /^  workflow_run:/m);
    assert.doesNotMatch(requestWorkflow, /uses: actions\/checkout|\.\/gradlew|secrets\./);
    const build = workflow.split('\n  build:\n')[1].split('\n  publish:\n')[0];
    assert.match(build, /^    cache-mode: none$/m);
});

test('the confirmed release can target both environments with one SHA', () => {
    const input = {GITHUB_EVENT_NAME: 'workflow_run', UPSTREAM_WORKFLOW: '.github/workflows/publish-uikit-compose-release.yml',
        PROM_ENABLED: 'true'};
    const request = {tag: 'release-11-11-2026', sha, version: '0.58.0'};
    assert.deepEqual(prepare(input, undefined, request).values, {
        source: 'release', sha, channel: 'stable', pull_request: '', apply: 'true', targets: '["dev","prom"]',
        release_version: '0.58.0',
    });
    assert.equal(prepare({...input, DEV_ENABLED: ''}, undefined, request).values.targets, '["prom"]');
    assert.notEqual(prepare(input, undefined, {...request, tag: 'develop'}).status, 0);
    assert.notEqual(prepare(input, undefined, {...request, version: '0.58.0-dev'}).status, 0);
    assert.match(release, /compose-central-release\.sh wait[\s\S]*Record the confirmed release for preview publication/);
    assert.match(release, /SHA: \$\{\{ needs\.publish-uikit\.outputs\.sha \}\}/);
    assert.doesNotMatch(workflow, /^  workflow_call:/m);
    assert.match(workflow, /fail-fast: false/);
    assert.match(workflow, /artifact-ids: \$\{\{ needs\.build\.outputs\.artifact_id \}\}/);
    assert.doesNotMatch(workflow.split('\n  publish:')[0], /secrets\./);
});

test('publication reads only the named secrets from the target environment', () => {
    const publish = workflow.split('\n  publish:\n')[1];
    assert.match(publish, /^    environment: preview-\$\{\{ matrix\.target \}\}$/m);
    assert.deepEqual([...publish.matchAll(/\bsecrets\.([A-Z_]+)/g)].map(([, name]) => name), [
        'DSB_API_URL', 'DSB_CLIENT_ID', 'DSB_CLIENT_SECRET',
    ]);
    assert.doesNotMatch(workflow, /secrets\s*\[/);
    assert.doesNotMatch(release, /secrets:\s*inherit/);
});

const central = (args, response, code = 0) => temporary(directory => {
    writeFileSync(join(directory, 'curl'), '#!/bin/sh\nprintf "%s\\n" "$MOCK_RESPONSE"\nexit "$MOCK_CODE"\n', {mode: 0o755});
    return spawnSync('bash', [centralScript, ...args], {encoding: 'utf8', env: {
        ...process.env, PATH: `${directory}:${process.env.PATH}`, PP_AUTH_TOKEN: 'test-token', MOCK_RESPONSE: response,
        MOCK_CODE: String(code),
    }});
});

test('a successful Central upload returns a deployment ID and rejects failures', () => {
    assert.equal(central(['upload', 'bundle.zip'], deployment).stdout.trim(), deployment);
    assert.notEqual(central(['upload', 'bundle.zip'], deployment, 22).status, 0);
    assert.notEqual(central(['upload', 'bundle.zip'], '{}').status, 0);
});

test('Central must report PUBLISHED for the expected deployment and exact UIKit coordinates', () => {
    const coordinate = 'pkg:maven/io.github.salute-developers/sdds-uikit-compose@0.58.0';
    const args = ['wait', deployment, '0.58.0'];
    const status = (deploymentState, purl, deploymentId = deployment) => JSON.stringify({deploymentState, deploymentId, purls: [purl]});
    assert.equal(central(args, status('PUBLISHED', coordinate)).status, 0);
    assert.notEqual(central(args, status('PUBLISHED', `${coordinate}-dev`)).status, 0);
    assert.notEqual(central(args, status('PUBLISHED', coordinate, 'different-deployment')).status, 0);
    assert.notEqual(central(args, status('FAILED', coordinate)).status, 0);
});

const publishJob = workflow.split('\n  publish:\n')[1];
const freshnessScript = publishJob.split('        id: freshness\n')[1].split('        run: |\n')[1]
    .split('\n      - name:')[0].split('\n').map(line => line.slice(10)).join('\n');

function checkFreshness(numbers, code = 0) {
    return temporary(directory => {
        const output = join(directory, 'output');
        const summary = join(directory, 'summary');
        writeFileSync(output, '');
        writeFileSync(summary, '');
        writeFileSync(join(directory, 'gh'), `#!/bin/sh
test "$1" = api || exit 2
test "$2" = "repos/org/repo/actions/workflows/publish-preview-plugin.yml/runs?branch=develop&event=push&per_page=100" || exit 3
echo "$MOCK_RESPONSE"
exit "$MOCK_CODE"
`, {mode: 0o755});
        const result = spawnSync('bash', ['-e', '-o', 'pipefail', '-c', freshnessScript], {
            encoding: 'utf8',
            env: {...process.env, PATH: `${directory}:${process.env.PATH}`, GITHUB_RUN_NUMBER: '42',
                GITHUB_REPOSITORY: 'org/repo', GITHUB_OUTPUT: output, GITHUB_STEP_SUMMARY: summary,
                MOCK_RESPONSE: JSON.stringify({workflow_runs: numbers.map(run_number => ({run_number}))}),
                MOCK_CODE: String(code)},
        });
        return {status: result.status, output: readFileSync(output, 'utf8'), summary: readFileSync(summary, 'utf8')};
    });
}

test('publish queues per environment and only develop skips superseded pushes', () => {
    assert.match(publishJob, /concurrency:\n      group: preview-publish-\$\{\{ matrix.target \}\}\n      queue: max/);
    assert.match(publishJob, /id: freshness\n        if: needs.prepare.outputs.source == 'develop'/);
    for (const step of ['Dry run and publish', 'Record published coordinates']) {
        assert.ok(publishJob.includes(`- name: ${step}\n        if: steps.freshness.outputs.skip != 'true'`));
    }
    assert.deepEqual(checkFreshness([42, 41]), {status: 0, output: '', summary: ''});
    const old = checkFreshness([42, 43, 41]);
    assert.equal(old.status, 0);
    assert.equal(old.output, 'skip=true\n');
    assert.match(old.summary, /#43/);
});

test('develop publication fails closed when the run list is unavailable or stale', () => {
    assert.notEqual(checkFreshness([]).status, 0);
    assert.notEqual(checkFreshness([41]).status, 0);
    assert.notEqual(checkFreshness([42], 1).status, 0);
});
