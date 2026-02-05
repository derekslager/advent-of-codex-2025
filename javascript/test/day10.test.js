const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day10');

const SAMPLE = `[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}
[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}
`;

test('day10 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 7);
});

test('day10 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 33n);
});
