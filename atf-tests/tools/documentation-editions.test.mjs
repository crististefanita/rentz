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

const en = () => new Map([
  ['README.md', guide('At a glance', 'Rules')], ['docs/rules.md', '# Rules\n## Scoring\n']
]);
const ro = () => new Map([
  ['README.md', guide('Pe scurt', 'Reguli')], ['docs/rules.md', '# Reguli\n## Scor\n<a id="scoring"></a>\n']
]);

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
