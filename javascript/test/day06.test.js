const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day06');

const SAMPLE = `123 328  51 64
 45 64  387 23
  6 98  215 314
*   +   *   +
`;

test('day06 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 4277556n);
});

test('day06 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 3263827n);
});
