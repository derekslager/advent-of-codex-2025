const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day05');

const SAMPLE = `3-5
10-14
16-20
12-18

1
5
8
11
17
32
`;

test('day05 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 3);
});

test('day05 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 14n);
});
