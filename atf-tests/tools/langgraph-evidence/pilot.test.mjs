import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { mkdir, mkdtemp, rm, writeFile } from 'node:fs/promises';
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
async function fixture(t) {
  const root = await mkdtemp(join(tmpdir(), 'rentz-evidence-'));
  t.after(() => rm(root, { recursive: true, force: true }));
  const signed = join(root, 'signed');
  const tasks = [];
  const lines = [];
  for (const [module, task, producer, receiptName] of [
    ['game-core', ':game-core:test', 'ui-sanity', 'ui-sanity-build-qualification.json'],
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
      sourceCommit: source, status: 'PASS', gradleTestEvidenceSha256: sealSha256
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
