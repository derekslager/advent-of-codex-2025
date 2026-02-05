const day01 = require('./days/day01');
const day02 = require('./days/day02');
const day03 = require('./days/day03');
const day04 = require('./days/day04');
const day05 = require('./days/day05');
const day06 = require('./days/day06');
const day07 = require('./days/day07');
const day08 = require('./days/day08');
const day09 = require('./days/day09');
const day10 = require('./days/day10');
const day11 = require('./days/day11');
const day12 = require('./days/day12');

const DAYS = {
  1: day01,
  2: day02,
  3: day03,
  4: day04,
  5: day05,
  6: day06,
  7: day07,
  8: day08,
  9: day09,
  10: day10,
  11: day11,
  12: day12,
};

function formatValue(value) {
  return typeof value === 'bigint' ? value.toString() : String(value);
}

module.exports = {
  DAYS,
  formatValue,
};
