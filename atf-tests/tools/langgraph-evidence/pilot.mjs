import { Annotation, END, START, StateGraph } from '@langchain/langgraph';
import { createHash } from 'node:crypto';
import { lstat, readFile, realpath, writeFile } from 'node:fs/promises';
import { dirname, isAbsolute, relative, resolve, sep } from 'node:path';
import { pathToFileURL } from 'node:url';
import { isDeepStrictEqual } from 'node:util';

const digest = bytes => createHash('sha256').update(bytes).digest('hex');
const sha = /^[a-f0-9]{64}$/;
const commit = /^[a-f0-9]{40}$/;
const tasks = { 'game-core': ':game-core:test', app: ':app:testDebugUnitTest' };

async function bytes(path) {
  const stat = await lstat(path);
  if (!stat.isFile() || stat.isSymbolicLink() || stat.size > 4 * 1024 * 1024) {
    throw new Error('Expected a bounded evidence file.');
  }
  return readFile(path);
}
async function json(path) {
  const data = await bytes(path);
  return { body: JSON.parse(data.toString('utf8')), sha256: digest(data) };
}
function inside(root, file) {
  const path = relative(root, file);
  return path && path !== '..' && !path.startsWith('..' + sep) && !isAbsolute(path);
}
async function inspect(name, path, expected, jsonFile = false) {
  try {
    if (!sha.test(expected)) throw new Error('Missing evidence digest.');
    const data = await bytes(path);
    if (digest(data) !== expected) throw new Error('Different SHA-256.');
    return { name, status: 'MATCHED', sha256: expected,
      value: jsonFile ? JSON.parse(data.toString('utf8')) : data.toString('utf8') };
  } catch (error) {
    return { name, status: error.code === 'ENOENT' ? 'MISSING' : 'INVALID' };
  }
}
function summary({ value, ...observation }) {
  return observation;
}

async function observeTasks({ signed, seal }) {
  if (!Array.isArray(seal.tasks) || seal.tasks.map(task => task.module).join(',') !== 'game-core,app') {
    throw new Error('Unexpected Gradle task order or population.');
  }
  const attempt = dirname(signed);
  const observations = [];
  for (const task of seal.tasks) {
    const { module } = task;
    const checks = [];
    const execution = await inspect('decision', resolve(signed, 'gradle-tests', module + '.json'), task.decisionSha256, true);
    if (execution.status === 'MATCHED' &&
        (execution.value.task !== tasks[module] || execution.value.decision !== task.decision ||
         execution.value.inputsSha256 !== task.inputsSha256)) execution.status = 'INVALID';
    checks.push(summary(execution));
    const buildLog = await inspect('build-log', resolve(signed, 'build.log'), seal.logSha256);
    const line = '> Task ' + tasks[module] + (task.decision === 'REUSED' ? ' SKIPPED' : '');
    if (buildLog.status === 'MATCHED' && !attests(buildLog.value, line)) buildLog.status = 'INVALID';
    checks.push(summary(buildLog));
    if (!['REUSED', 'EXECUTED'].includes(task.decision) || !Array.isArray(task.xml) || !task.xml.length) {
      throw new Error('Invalid task record for ' + module);
    }
    const names = new Set();
    for (const row of task.xml) {
      if (!/^TEST-[A-Za-z0-9_.$-]+\.xml$/.test(row.file) || names.has(row.file)) throw new Error('Invalid XML inventory.');
      names.add(row.file);
      const xml = await inspect(row.file, resolve(signed, 'tests', module, row.file), row.sha256);
      checks.push(summary(xml));
    }
    if (task.decision === 'REUSED') {
      const producerDirectories = module === 'app' ? ['regression/android-jvm'] : ['ui-sanity', 'ui-build'];
      const original = resolve(task.origin?.run ?? '');
      if (!producerDirectories.some(path => relative(resolve(attempt, path), original) === '')) {
        throw new Error('Unexpected original run.');
      }
      const physicalRun = await realpath(original).catch(error => {
        if (error.code === 'ENOENT') return null;
        throw error;
      });
      if (physicalRun && relative(original, physicalRun) !== '') {
        throw new Error('Original run uses a linked producer directory.');
      }
      const receiptName = module === 'app' ? 'result.json' : 'ui-sanity-build-qualification.json';
      const originalFiles = await Promise.all([
        inspect('original-receipt', resolve(original, receiptName), task.origin.receiptSha256, true),
        inspect('original-seal', resolve(original, 'gradle-test-evidence.json'), task.origin.sealSha256, true)
      ]);
      const [receipt, originalSeal] = originalFiles;
      if (receipt.status === 'MATCHED' && (receipt.value.status !== 'PASS' ||
            receipt.value.sourceCommit !== seal.sourceCommit ||
            receipt.value.gradleTestEvidenceSha256 !== task.origin.sealSha256)) receipt.status = 'INVALID';
      if (originalSeal.status === 'MATCHED') {
        const retained = originalSeal.value.tasks?.find(row => row.module === module);
        const logName = module === 'app' ? 'gradle.log' : 'build.log';
        if (!retained || retained.decision !== 'EXECUTED' || retained.inputsSha256 !== task.inputsSha256 ||
            originalSeal.value.sourceFingerprint !== seal.sourceFingerprint ||
            originalSeal.value.sourceCommit !== seal.sourceCommit || originalSeal.value.log !== logName ||
            !isDeepStrictEqual(retained.xml, task.xml)) {
          originalSeal.status = 'INVALID';
        } else {
          const previousLog = await inspect('original-log', resolve(original, logName), originalSeal.value.logSha256);
          if (previousLog.status === 'MATCHED' && !attests(previousLog.value, '> Task ' + tasks[module])) {
            previousLog.status = 'INVALID';
          }
          checks.push(summary(previousLog));
          const originalXml = module === 'app' ? original : resolve(original, 'tests', module);
          for (const row of retained.xml) {
            checks.push(summary(await inspect('original/' + row.file, resolve(originalXml, row.file), row.sha256)));
          }
        }
      }
      checks.push(...originalFiles.map(summary));
    }
    observations.push({ task: tasks[module], decision: task.decision, checks });
  }
  return { observations };
}

function attests(log, taskLine) {
  const lines = log.split(/\r?\n/);
  return lines.includes(taskLine) && lines.some(line => /^BUILD SUCCESSFUL(?: |$)/.test(line));
}

const State = Annotation.Root({
  signed: Annotation(), seal: Annotation(), binding: Annotation(), observations: Annotation(), verdict: Annotation()
});

const graph = new StateGraph(State)
  .addNode('inspectTaskEvidence', observeTasks)
  .addNode('classifyReceipts', ({ observations }) => {
    const results = observations.flatMap(task => task.checks.map(check => check.status));
    return { verdict: results.includes('INVALID') ? 'INVALID_EVIDENCE'
      : results.includes('MISSING') ? 'WAITING_EVIDENCE' : 'RECEIPTS_MATCHED' };
  })
  .addEdge(START, 'inspectTaskEvidence')
  .addEdge('inspectTaskEvidence', 'classifyReceipts')
  .addEdge('classifyReceipts', END)
  .compile();

export async function review(reportPath, signedDirectory, checkpointPath, priorPath) {
  const signed = await realpath(signedDirectory);
  const attempt = dirname(signed);
  const output = resolve(checkpointPath);
  const parent = await realpath(dirname(output));
  if (!inside(attempt, output) || (parent !== attempt && !inside(attempt, parent)) || inside(signed, output)) {
    throw new Error('Write the checkpoint beside the evidence in a fresh external file.');
  }
  const [rag, build, seal] = await Promise.all([
    json(reportPath), json(resolve(signed, 'build-qualification.json')), json(resolve(signed, 'gradle-test-evidence.json'))
  ]);
  const gate = rag.body.gates?.find(entry => entry.id === 'release-build');
  const source = rag.body.candidate?.sourceCommit;
  const buildApk = build.body.productApkSha256;
  if (!commit.test(source) || source !== build.body.sourceCommit || source !== seal.body.sourceCommit ||
      gate?.status !== 'PASS' || gate.receiptSha256 !== build.sha256 ||
      typeof buildApk !== 'string' || !sha.test(gate.artifactSha256) || gate.artifactSha256 !== buildApk.toLowerCase() ||
      build.body.gradleTestEvidenceSha256 !== seal.sha256) {
    throw new Error('The build seal is not bound to the RAG candidate.');
  }
  const binding = { source, build: build.sha256, seal: seal.sha256, apk: gate.artifactSha256 };
  let resumedFrom = null;
  if (priorPath) {
    const prior = await json(priorPath);
    if (prior.body.kind !== 'rentz-gradle-evidence-review' || !isDeepStrictEqual(prior.body.binding, binding)) {
      throw new Error('The checkpoint belongs to a different candidate.');
    }
    resumedFrom = prior.sha256;
  }
  const state = await graph.invoke({ signed, seal: seal.body, binding });
  const result = { schemaVersion: 1, kind: 'rentz-gradle-evidence-review', authority: 'advisory',
    binding, ragReportSha256: rag.sha256, resumedFrom, verdict: state.verdict, tasks: state.observations };
  await writeFile(output, JSON.stringify(result, null, 2) + '\n', { flag: 'wx' });
  return result;
}

if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
  const [report, signed, checkpoint, prior] = process.argv.slice(2);
  if (!report || !signed || !checkpoint || process.argv.length > 6) {
    throw new Error('Usage: node pilot.mjs <rag-report> <signed-run> <new-checkpoint> [prior-checkpoint]');
  }
  const result = await review(report, signed, checkpoint, prior);
  console.log(result.verdict);
  if (result.verdict !== 'RECEIPTS_MATCHED') process.exitCode = 2;
}
