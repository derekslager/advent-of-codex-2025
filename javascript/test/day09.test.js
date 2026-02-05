const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day09');

const SAMPLE = `7,1
11,1
11,7
9,7
9,5
2,5
2,3
7,3
`;

test('day09 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 50n);
});

test('day09 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 24n);
});
