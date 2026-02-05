#!/usr/bin/env node
const fs = require('node:fs');
const path = require('node:path');
const { performance } = require('node:perf_hooks');

const { DAYS, formatValue } = require('./src');

function usage() {
  console.error('Usage: node run.js --day <N> [--input <PATH>]');
}

function parseArgs(argv) {
  let day = null;
  let input = null;
  for (let i = 0; i < argv.length; i += 1) {
    const arg = argv[i];
    if (arg === '-d' || arg === '--day') {
      day = Number(argv[i + 1]);
      i += 1;
    } else if (arg === '-i' || arg === '--input') {
      input = argv[i + 1];
      i += 1;
    } else if (arg === '-h' || arg === '--help') {
      usage();
      process.exit(0);
    } else {
      throw new Error(`unknown arg: ${arg}`);
    }
  }
  if (!Number.isInteger(day)) {
    throw new Error('--day is required');
  }
  return { day, input };
}

function runOne(day, inputText) {
  const solver = DAYS[day];
  if (!solver) {
    throw new Error(`day ${day} not implemented`);
  }

  const start1 = performance.now();
  const part1 = solver.solvePart1(inputText);
  const dur1 = performance.now() - start1;

  console.log(`Part 1: ${formatValue(part1)} (${dur1.toFixed(3)}ms)`);

  if (typeof solver.solvePart2 === 'function') {
    const start2 = performance.now();
    const part2 = solver.solvePart2(inputText);
    const dur2 = performance.now() - start2;
    console.log(`Part 2: ${formatValue(part2)} (${dur2.toFixed(3)}ms)`);
  } else {
    console.log('Part 2: N/A');
  }
}

function main() {
  try {
    const args = parseArgs(process.argv.slice(2));
    const inputPath = args.input
      ? path.resolve(args.input)
      : path.resolve(__dirname, `../resources/day${args.day}-input.txt`);
    const input = fs.readFileSync(inputPath, 'utf8');
    runOne(args.day, input);
  } catch (err) {
    usage();
    console.error(err instanceof Error ? err.message : err);
    process.exit(1);
  }
}

main();
