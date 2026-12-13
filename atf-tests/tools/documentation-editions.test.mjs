import assert from 'node:assert/strict';
import test from 'node:test';
import { checkReview, inspectEditions } from './documentation-editions.mjs';

const ticks = '\x60'.repeat(3);
const guide = (heading, label, edge = 'A --> B', command = 'node check.mjs') => [
  '# Rentz', '## ' + heading, label + ' [' + label + '](docs/rules.md#scoring)',
  ticks + 'powershell', command, ticks,
  ticks + 'mermaid', 'flowchart LR', 'accTitle: ' + label,
  'A[' + label + ']', edge, 'B[Engine]', ticks, ''
].join('\n');

const index = 'docs/testing/execution/README.md';
const routes = new Map([
  ['rentz/verification/ATF_TestMatrix.md', ['module-level-matrix']],
  ['rentz/verification/ATF_TestingGuide.md', ['focused-selection-receipt']],
  ['rentz/verification/ATF_ExecutableTests.md', []],
  ['rentz/adapters/ATF_Android.md', []],
  ['../atf-ui-browser/README.md', ['compilare-și-verificări-locale']],
  ['rentz/verification/ATF_Qualification.md', ['quick-jvm-impact', 'colecții-și-populații', 'recovering-qualification']]
]);

function withExecutionIndex(entries, orientation) {
  const links = [];
  for (const [file, anchors] of routes) {
    entries.set(('docs/' + file).replace('docs/../', ''), [
      '# Owner', ...anchors.map(anchor => '<a id="' + anchor + '"></a>'), ''
    ].join('\n'));
    const destinations = anchors.length ? anchors.map(anchor => file + '#' + anchor) : [file];
    links.push(...destinations.map(destination => '[Owner](../../' + destination + ')'));
  }
  entries.set(index, ['# Execution', orientation, ...links, ''].join('\n'));
  return entries;
}

const en = () => withExecutionIndex(new Map([
  ['README.md', guide('At a glance', 'Rules')], ['docs/rules.md', '# Rules\n## Scoring\n']
]), '<a id="overview"></a>\n## At a glance');
const ro = () => withExecutionIndex(new Map([
  ['README.md', guide('Pe scurt', 'Reguli')], ['docs/rules.md', '# Reguli\n## Scor\n<a id="scoring"></a>\n']
]), '## Pe scurt');

test('translated prose, labels and CRLF preserve the technical contract', () => {
  const result = inspectEditions(en(), ro());
  assert.deepEqual(result.problems, []);
  const withCrlf = new Map([...ro()].map(([path, text]) => [path, text.replaceAll('\n', '\r\n')]));
  assert.deepEqual(inspectEditions(en(), withCrlf), result);
  assert.deepEqual(checkReview(result, result.review, result.review), []);
});

test('one valid command and one valid link can still disagree with their counterparts', () => {
  const romanian = ro();
  romanian.set('README.md', guide('Pe scurt', 'Reguli', 'A --> B', 'node check.mjs --other')
    .replace('#scoring', '#different'));
  assert.deepEqual(inspectEditions(en(), romanian).problems, [
    { code: 'EXAMPLE', path: 'README.md', index: 1 },
    { code: 'LINK', path: 'README.md', enOnly: ['docs/rules.md#scoring'], roOnly: ['docs/rules.md#different'] }
  ]);
});

test('a removed guide, missing heading and reversed graph edge fail independently', () => {
  const romanian = ro();
  romanian.set('README.md', guide('Pe scurt', 'Reguli', 'B --> A') + '### Scor\n');
  romanian.delete('docs/rules.md');
  assert.deepEqual(inspectEditions(en(), romanian).problems.map(problem => problem.code),
    ['OUTLINE', 'DIAGRAM', 'COUNTERPART']);
});

test('a prose-only edit invalidates the recorded review even when the structure agrees', () => {
  const romanian = ro();
  const original = inspectEditions(en(), romanian);
  romanian.set('docs/rules.md', romanian.get('docs/rules.md') + 'Se aplică alt profil.\n');
  const current = inspectEditions(en(), romanian);
  assert.deepEqual(current.problems, []);
  assert.notEqual(current.review.romanianSha256, original.review.romanianSha256);
  assert.deepEqual(checkReview(current, original.review, original.review).map(problem => problem.code),
    ['UNREVIEWED', 'UNREVIEWED']);
});
test('Atlas requires both edition entry anchors outside code fences', () => {
  const english = en();
  const romanian = ro();
  english.set(index, english.get(index).replace('<a id="overview"></a>', ''));
  romanian.set(index, romanian.get(index).replace('## Pe scurt', '## Execuție'));
  assert.deepEqual(inspectEditions(english, romanian).problems, [
    { code: 'EXECUTION_ANCHOR', path: index, edition: 'EN', destination: '#overview' },
    { code: 'EXECUTION_ANCHOR', path: index, edition: 'RO', destination: '#pe-scurt' }
  ]);
});

test('Atlas fails when both editions drop the same owner or point to a missing anchor', () => {
  const english = en();
  const romanian = ro();
  const android = 'docs/rentz/adapters/ATF_Android.md';
  const qualification = 'docs/rentz/verification/ATF_Qualification.md';
  const resume = '<a id="recovering-qualification"></a>';
  for (const edition of [english, romanian]) {
    edition.set(index, edition.get(index).replace('[Owner](../../rentz/adapters/ATF_Android.md)\n', ''));
    edition.set(qualification, edition.get(qualification).replace(resume, [ticks, resume, ticks].join('\n')));
  }
  assert.deepEqual(inspectEditions(english, romanian).problems.filter(problem => problem.path === index), [
    { code: 'EXECUTION_ROUTE', path: index, edition: 'EN', destination: android },
    { code: 'EXECUTION_TARGET', path: index, edition: 'EN', destination: qualification + '#recovering-qualification' },
    { code: 'EXECUTION_ROUTE', path: index, edition: 'RO', destination: android },
    { code: 'EXECUTION_TARGET', path: index, edition: 'RO', destination: qualification + '#recovering-qualification' }
  ]);
});
