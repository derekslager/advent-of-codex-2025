const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day04');

const SAMPLE = `..@@.@@@@.
@@@.@.@.@@
@@@@@.@.@@
@.@@@@..@.
@@.@@@@.@@
.@@@@@@@.@
.@.@.@.@@@
@.@@@.@@@@
.@@@@@@@@.
@.@.@@@.@.
`;

test('day04 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 13);
});

test('day04 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 43);
});
