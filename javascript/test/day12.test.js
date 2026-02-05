const test = require('node:test');
const assert = require('node:assert/strict');
const { solvePart1 } = require('../src/days/day12');

const SAMPLE = `0:
###
##.
##.

1:
###
##.
.##

2:
.##
###
##.

3:
##.
###
##.

4:
###
#..
###

5:
###
.#.
###

4x4: 0 0 0 0 2 0
12x5: 1 0 1 0 2 2
12x5: 1 0 1 0 3 2
`;

test('day12 part1 sample', () => {
  assert.equal(solvePart1(SAMPLE), 2);
});
