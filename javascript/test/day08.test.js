const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1WithLimit, solvePart2 } = require('../src/days/day08');

const SAMPLE = `162,817,812
57,618,57
906,360,560
592,479,940
352,342,300
466,668,158
542,29,236
431,825,988
739,650,466
52,470,668
216,146,977
819,987,18
117,168,530
805,96,715
346,949,466
970,615,88
941,993,340
862,61,35
984,92,344
425,690,689
`;

test('day08 part1 sample', () => {
  assert.equal(solvePart1WithLimit(SAMPLE, 10), 40n);
});

test('day08 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE), 25272n);
});
