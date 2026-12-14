import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { posix, resolve } from 'node:path';
import { pathToFileURL } from 'node:url';
import { isDeepStrictEqual } from 'node:util';

// Adapted from the Whist documentation-editions check. Rentz keeps its release
// snapshots, feedback and imported library guides under their existing owners.
const reviewFile = 'config/documentation-editions.json';
const executionIndex = 'docs/testing/execution/README.md';
const executionRoutes = [
  'docs/rentz/verification/ATF_TestMatrix.md#module-level-matrix',
  'docs/rentz/verification/ATF_TestingGuide.md#focused-selection-receipt',
  'docs/rentz/verification/ATF_ExecutableTests.md',
  'docs/rentz/adapters/ATF_Android.md',
  'atf-ui-browser/README.md#compilare-și-verificări-locale',
  'docs/rentz/verification/ATF_Qualification.md#quick-jvm-impact',
  'docs/rentz/verification/ATF_Qualification.md#colecții-și-populații',
  'docs/rentz/verification/ATF_Qualification.md#recovering-qualification'
];
const fence = /^ {0,3}(~{3,}|\x60{3,})([\w+-]*)\s*$/;
const link = /!?\[(?:[^[\]]|\[[^[\]]*\])*\]\(\s*((?:[^()\s]|\([^()]*\))+)(?:\s+"[^"]*")?\s*\)/g;
const localGitHub = /^https:\/\/github\.com\/crististefanita\/rentz\/(?:blob|tree)\/(?:main|main_RO)\//;
const governanceSource = /^(https:\/\/github\.com\/crististefanita\/atf_j0\/blob\/)main_RO\//;
const utf8 = new TextDecoder('utf-8', { fatal: true });

const isGuide = path => path.endsWith('.md')
  && !/^(?:artifacts\/\d[^/]*\/|docs\/feedback\/|lib\/README\.)/.test(path);

function git(root, args, input) {
  const result = spawnSync('git', ['-C', root, ...args], {
    input, windowsHide: true, timeout: 30_000, maxBuffer: 32 * 1024 * 1024,
    env: { ...process.env, GIT_TERMINAL_PROMPT: '0' }
  });
  if (result.error) throw result.error;
  if (result.status !== 0) throw new Error('Git ' + args[0] + ' failed: ' + result.stderr.toString().trim());
  return result.stdout;
}

function readEdition(root, ref) {
  const commit = git(root, ['rev-parse', '--verify', '--end-of-options', ref + '^{commit}']).toString().trim();
  const paths = utf8.decode(git(root, ['ls-tree', '-r', '-z', '--name-only', commit])).split('\0').filter(isGuide);
  if (!paths.length || paths.some(path => /[\r\n]/.test(path))) {
    throw new Error('Invalid documentation inventory at ' + commit);
  }

  const requests = [...paths, reviewFile].map(path => commit + ':' + path);
  const bytes = git(root, ['cat-file', '--batch'], requests.join('\n') + '\n');
  const files = new Map();
  let start = 0;
  let review;
  for (const [index, path] of [...paths, reviewFile].entries()) {
    const end = bytes.indexOf(10, start);
    if (end < 0) throw new Error('Truncated Git response at ' + path);
    const header = utf8.decode(bytes.subarray(start, end));
    if (index === paths.length && header === requests[index] + ' missing') break;
    const match = /^(?:[a-f0-9]{40}|[a-f0-9]{64}) blob (\d+)$/.exec(header);
    if (!match) throw new Error('Expected Git blob for ' + path);
    const next = end + 1 + Number(match[1]);
    if (bytes[next] !== 10) throw new Error('Truncated Git blob for ' + path);
    const text = utf8.decode(bytes.subarray(end + 1, next));
    if (index < paths.length) files.set(path, text);
    else review = JSON.parse(text);
    start = next + 1;
  }
  return { commit, files, review };
}

function targetOf(file, href) {
  if (/^[a-z][a-z0-9+.-]*:/i.test(href) && !localGitHub.test(href)) return href.replace(governanceSource, '$1main/');
  const [target, fragment] = href.replace(localGitHub, '').split('#', 2);
  const resolved = localGitHub.test(href) ? target
    : target ? posix.normalize(posix.join(posix.dirname(file), target)) : file;
  return decodeURIComponent(resolved).replace(/\/$/, '') +
    (fragment ? '#' + decodeURIComponent(fragment) : '');
}

function mermaidLine(line) {
  const statement = line.trim();
  if (/^acc(?:Title|Descr):/.test(statement)) return '';
  if (statement.startsWith('%%')) return statement;
  return statement
    .replace(/\|[^|]*\|/g, '||')
    .replace(/\[\[?[^\[\]]*\]\]?/g, '[]')
    .replace(/\{(?!\{)[^{}]*\}/g, '{}')
    .replace(/^(state\s+)"[^"]+"\s+as\s+/, '$1')
    .replace(/^((?:participant|actor)\s+\S+)\s+as\s+.+$/, '$1')
    .replace(/^((?:loop|opt|alt|else|par|and|critical|break))\s+.+$/, '$1')
    .replace(/^((?:Note\s+[^:]+|[\w*[\]]+\s*[-.]+[x>]+\s*[\w*[\]]+)\s*):.*$/, '$1')
    .trimEnd();
}

const normalized = text => text.replaceAll('\r\n', '\n');
const sorted = set => [...set].sort();

function contract(path, text) {
  const headings = [], snippets = [], diagrams = [];
  const destinations = new Set(), anchors = new Set();
  let block;

  for (const line of normalized(text).split('\n')) {
    const marker = fence.exec(line);
    if (block) {
      if (marker && !marker[2] && marker[1][0] === block.marker[0] && marker[1].length >= block.marker.length) {
        const { type, body } = block;
        if (type === 'mermaid') diagrams.push(body.map(mermaidLine).filter(Boolean));
        else snippets.push([type, type === 'text' ? '' : body.join('\n').trim()]);
        block = undefined;
      } else {
        block.body.push(line.trimEnd());
      }
      continue;
    }
    if (marker) {
      block = { marker: marker[1], type: marker[2].toLowerCase(), body: [] };
      continue;
    }
    const heading = /^(#{1,6})\s+(.+?)\s*$/.exec(line);
    if (heading) {
      headings.push(heading[1].length);
      // The short orientation headings yield plain GitHub slugs.
      if (/^[\p{L}\p{N}]+(?: +[\p{L}\p{N}]+)*$/u.test(heading[2])) {
        anchors.add(heading[2].toLowerCase().replaceAll(/ +/g, '-'));
      }
    }
    const explicitAnchor = /^ *<a id="([^"]+)"><\/a> *$/.exec(line);
    if (explicitAnchor) anchors.add(explicitAnchor[1]);
    for (const [, destination] of line.matchAll(link)) destinations.add(targetOf(path, destination));
  }
  if (block) throw new Error('Unclosed fence in ' + path);
  return { headings, snippets, diagrams, destinations: sorted(destinations), anchors };
}

function digest(files) {
  const hash = createHash('sha256');
  for (const path of sorted(files.keys())) {
    const blob = createHash('sha256').update(normalized(files.get(path))).digest('hex');
    hash.update(path + '\t' + blob + '\n');
  }
  return hash.digest('hex');
}

function checkExecutionIndex(files, edition, anchor) {
  const page = files.get(executionIndex);
  const issue = (code, destination) => ({ code, path: executionIndex, edition, destination });
  if (!page) return [issue('EXECUTION_INDEX', executionIndex)];

  const { anchors, destinations } = contract(executionIndex, page);
  const problems = [];
  if (!anchors.has(anchor)) problems.push(issue('EXECUTION_ANCHOR', '#' + anchor));
  for (const route of executionRoutes) {
    if (!destinations.includes(route)) problems.push(issue('EXECUTION_ROUTE', route));
  }
  for (const destination of destinations.filter(value => !/^[a-z][a-z0-9+.-]*:/i.test(value))) {
    const [path, fragment] = destination.split('#', 2);
    const target = files.get(path);
    if (!target || (fragment && !contract(path, target).anchors.has(fragment))) {
      problems.push(issue('EXECUTION_TARGET', destination));
    }
  }
  return problems;
}

export function inspectEditions(english, romanian) {
  const problems = [];
  const fields = {
    headings: 'OUTLINE', snippets: 'EXAMPLE', diagrams: 'DIAGRAM', destinations: 'LINK'
  };
  problems.push(...checkExecutionIndex(english, 'EN', 'overview'), ...checkExecutionIndex(romanian, 'RO', 'pe-scurt'));
  if (!/^## At a glance\s*$/m.test(english.get('README.md') ?? '')
    || !/^## Pe scurt\s*$/m.test(romanian.get('README.md') ?? '')) {
    problems.push({ code: 'ORIENTATION', path: 'README.md' });
  }
  for (const path of sorted(new Set([...english.keys(), ...romanian.keys()]))) {
    if (!english.has(path) || !romanian.has(path)) {
      problems.push({ code: 'COUNTERPART', path, missing: english.has(path) ? 'RO' : 'EN' });
      continue;
    }
    const en = contract(path, english.get(path));
    const ro = contract(path, romanian.get(path));
    for (const [field, code] of Object.entries(fields)) {
      if (isDeepStrictEqual(en[field], ro[field])) continue;
      const details = field === 'destinations' ? {
        enOnly: en[field].filter(value => !ro[field].includes(value)),
        roOnly: ro[field].filter(value => !en[field].includes(value))
      } : {
        index: Array.from({ length: Math.max(en[field].length, ro[field].length) })
          .findIndex((_, i) => !isDeepStrictEqual(en[field][i], ro[field][i])) + 1
      };
      problems.push({ code, path, ...details });
    }
  }
  return { problems, review: {
    schemaVersion: 1, documents: english.size, englishSha256: digest(english), romanianSha256: digest(romanian)
  } };
}

export function checkReview(result, englishReview, romanianReview) {
  const problems = [...result.problems];
  for (const [edition, review] of [['EN', englishReview], ['RO', romanianReview]]) {
    if (!isDeepStrictEqual(result.review, review)) problems.push({ code: 'UNREVIEWED', path: reviewFile, edition });
  }
  return problems;
}

if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
  try {
    const [mode, enRef, roRef, ...extra] = process.argv.slice(2);
    if (!['inspect', 'check'].includes(mode) || !enRef || !roRef || extra.length) {
      throw new Error('Use inspect|check <English Git ref> <Romanian Git ref>.');
    }
    const en = readEdition(process.cwd(), enRef);
    const ro = readEdition(process.cwd(), roRef);
    const result = inspectEditions(en.files, ro.files);
    const problems = mode === 'check' ? checkReview(result, en.review, ro.review) : result.problems;
    process.stdout.write(JSON.stringify({
      englishCommit: en.commit, romanianCommit: ro.commit, ...result, problems
    }, null, 2) + '\n');
    if (problems.length) process.exitCode = 1;
  } catch (error) {
    process.stderr.write(error.message + '\n');
    process.exitCode = 2;
  }
}
