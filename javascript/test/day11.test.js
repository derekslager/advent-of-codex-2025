const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1, solvePart2 } = require('../src/days/day11');

const SAMPLE1 = `aaa: you hhh
you: bbb ccc
bbb: ddd eee
ccc: ddd eee fff
ddd: ggg
eee: out
fff: out
ggg: out
hhh: ccc fff iii
iii: out
`;

const SAMPLE2 = `svr: aaa bbb
aaa: fft
fft: ccc
bbb: tty
tty: ccc
ccc: ddd eee
ddd: hub
hub: fff
eee: dac
dac: fff
fff: ggg hhh
ggg: out
hhh: out
`;

test('day11 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE1), 5n);
});

test('day11 part2 sample', () => {
  assert.equal(solvePart2(SAMPLE2), 2n);
});
