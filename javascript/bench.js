#!/usr/bin/env node
const fs = require('node:fs');
const path = require('node:path');
const { performance } = require('node:perf_hooks');
const { DAYS } = require('./src');

for (let day = 1; day <= 12; day += 1) {
  const solver = DAYS[day];
  const inputPath = path.resolve(__dirname, `../resources/day${day}-input.txt`);
  const input = fs.readFileSync(inputPath, 'utf8');

  const t1 = performance.now();
  solver.solvePart1(input);
  const d1 = performance.now() - t1;

  let d2 = null;
  if (typeof solver.solvePart2 === 'function') {
    const t2 = performance.now();
    solver.solvePart2(input);
    d2 = performance.now() - t2;
  }

  const p2 = d2 === null ? 'N/A' : `${d2.toFixed(3)}ms`;
  console.log(`Day ${day.toString().padStart(2, '0')}: part1 ${d1.toFixed(3)}ms, part2 ${p2}`);
}
