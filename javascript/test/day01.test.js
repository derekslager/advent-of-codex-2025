const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day01');

const SAMPLE = `L68
L30
R48
L5
R60
L55
L1
L99
R14
L82
`;

test('day01 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 3);
});

test('day01 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 6);
});

test('day01 part2 large rotation', () => {
  assert.equal(solvePart2('R1000\n'), 10);
});
