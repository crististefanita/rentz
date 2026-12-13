import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { mkdir, mkdtemp, rename, rm, symlink, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import test from 'node:test';
import { review } from './pilot.mjs';

const sha = value => createHash('sha256').update(value).digest('hex');
const source = 'a'.repeat(40);
const fingerprint = 'b'.repeat(64);
const apk = 'c'.repeat(64);
const xml = '<testsuite name="example.SampleTest"/>';

async function write(path, value) {
  const content = typeof value === 'string' ? value : JSON.stringify(value);
  await mkdir(dirname(path), { recursive: true });
  await writeFile(path, content);
  return sha(content);
}
async function fixture(t, { gameCoreRun = 'ui-sanity', receiptSource = source } = {}) {
  const root = await mkdtemp(join(tmpdir(), 'rentz-evidence-'));
  t.after(() => rm(root, { recursive: true, force: true }));
  const signed = join(root, 'signed');
  const tasks = [];
  const lines = [];
  for (const [module, task, producer, receiptName] of [
    ['game-core', ':game-core:test', gameCoreRun, 'ui-sanity-build-qualification.json'],
    ['app', ':app:testDebugUnitTest', 'regression/android-jvm', 'result.json']
  ]) {
    const run = join(root, producer);
    const decisionSha256 = await write(join(signed, 'gradle-tests', module + '.json'),
      { task, decision: 'REUSED', inputsSha256: fingerprint });
    const file = 'TEST-example.SampleTest.xml';
    const row = { file, tests: 1, sha256: await write(join(signed, 'tests', module, file), xml) };
    const log = module === 'app' ? 'gradle.log' : 'build.log';
    const logSha256 = await write(join(run, log), '> Task ' + task + '\nBUILD SUCCESSFUL in 1s\n');
    await write(module === 'app' ? join(run, file) : join(run, 'tests', module, file), xml);
    const sealSha256 = await write(join(run, 'gradle-test-evidence.json'), {
      sourceCommit: source, sourceFingerprint: fingerprint, log, logSha256, tasks: [
        { task, module, decision: 'EXECUTED', inputsSha256: fingerprint, xml: [row] }
      ]
    });
    const receiptSha256 = await write(join(run, receiptName), {
      sourceCommit: module === 'game-core' ? receiptSource : source,
      status: 'PASS', gradleTestEvidenceSha256: sealSha256
    });
    tasks.push({ task, module, decision: 'REUSED', inputsSha256: fingerprint, decisionSha256,
      origin: { run, receiptSha256, sealSha256 }, xml: [row] });
    lines.push('> Task ' + task + ' SKIPPED');
  }
  const logSha256 = await write(join(signed, 'build.log'), [...lines, 'BUILD SUCCESSFUL in 1s'].join('\n'));
  const gradleTestEvidenceSha256 = await write(join(signed, 'gradle-test-evidence.json'),
    { sourceCommit: source, sourceFingerprint: fingerprint, logSha256, tasks });
  const receiptSha256 = await write(join(signed, 'build-qualification.json'),
    { sourceCommit: source, productApkSha256: apk.toUpperCase(), gradleTestEvidenceSha256 });
  const report = join(root, 'rag.json');
  await write(report, { candidate: { sourceCommit: source },
    gates: [{ id: 'release-build', status: 'PASS', receiptSha256, artifactSha256: apk }] });
  return { root, signed, report };
}

test('replays a checkpoint after the exact original is restored', async t => {
  const { root, signed, report } = await fixture(t);
  const original = join(root, 'regression/android-jvm/TEST-example.SampleTest.xml');
  await rm(original);
  const checkpoint = join(root, 'waiting.json');
  const waiting = await review(report, signed, checkpoint);
  assert.equal(waiting.verdict, 'WAITING_EVIDENCE');
  await write(original, xml);
  const complete = await review(report, signed, join(root, 'complete.json'), checkpoint);
  assert.equal(complete.verdict, 'RECEIPTS_MATCHED');
  assert.match(complete.resumedFrom, /^[a-f0-9]{64}$/);
  assert.equal(complete.authority, 'advisory');
});

test('rejects a different checkpoint binding and a replaced original', async t => {
  const { root, signed, report } = await fixture(t);
  const prior = join(root, 'prior.json');
  await write(prior, { kind: 'rentz-gradle-evidence-review', binding: { source: 'd'.repeat(40) } });
  await assert.rejects(review(report, signed, join(root, 'blocked.json'), prior), /different candidate/);
  await write(join(root, 'ui-sanity/ui-sanity-build-qualification.json'), { status: 'PASS' });
  assert.equal((await review(report, signed, join(root, 'invalid.json'))).verdict, 'INVALID_EVIDENCE');
});

test('reviews the Actions layout and replays its checkpoint when the exact original returns', async t => {
  const { root, signed, report } = await fixture(t, { gameCoreRun: 'ui-build' });
  assert.equal((await review(report, signed, join(root, 'first.json'))).verdict, 'RECEIPTS_MATCHED');

  const original = join(root, 'ui-build/tests/game-core/TEST-example.SampleTest.xml');
  await rm(original);
  const waiting = join(root, 'waiting.json');
  assert.equal((await review(report, signed, waiting)).verdict, 'WAITING_EVIDENCE');

  await write(original, xml);
  const complete = await review(report, signed, join(root, 'complete.json'), waiting);
  assert.equal(complete.verdict, 'RECEIPTS_MATCHED');
  assert.match(complete.resumedFrom, /^[a-f0-9]{64}$/);
  assert.equal(complete.authority, 'advisory');
});

test('rejects altered Actions XML with an unchanged report population', async t => {
  const { root, signed, report } = await fixture(t, { gameCoreRun: 'ui-build' });
  await write(join(root, 'ui-build/tests/game-core/TEST-example.SampleTest.xml'), xml.replace('Sample', 'Tamper'));
  const result = await review(report, signed, join(root, 'altered.json'));
  assert.equal(result.verdict, 'INVALID_EVIDENCE');
  const core = result.tasks.find(task => task.task === ':game-core:test');
  assert.equal(core.checks.find(check => check.name === 'original/TEST-example.SampleTest.xml').status, 'INVALID');
});

test('rejects a sealed Actions receipt from a different source commit', async t => {
  const { root, signed, report } = await fixture(t, { gameCoreRun: 'ui-build', receiptSource: 'd'.repeat(40) });
  const result = await review(report, signed, join(root, 'foreign.json'));
  assert.equal(result.verdict, 'INVALID_EVIDENCE');
  const core = result.tasks.find(task => task.task === ':game-core:test');
  assert.equal(core.checks.find(check => check.name === 'original-receipt').status, 'INVALID');
});

test('rejects a sealed game-core producer in an unregistered directory', async t => {
  const { root, signed, report } = await fixture(t, { gameCoreRun: 'other-build' });
  await assert.rejects(review(report, signed, join(root, 'blocked.json')), /Unexpected original run/);
});

test('rejects a linked producer even when its files have the original digests', async t => {
  const { root, signed, report } = await fixture(t, { gameCoreRun: 'ui-build' });
  const original = join(root, 'ui-build');
  const alternate = join(root, 'other-build');
  await rename(original, alternate);
  await symlink(alternate, original, 'junction');
  await assert.rejects(review(report, signed, join(root, 'linked.json')), /linked producer directory/);
});
