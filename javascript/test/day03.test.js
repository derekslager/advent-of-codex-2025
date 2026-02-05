const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day03');

const SAMPLE = `987654321111111
811111111111119
234234234234278
818181911112111
`;

test('day03 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 357n);
});

test('day03 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 3121910778619n);
});
