# JavaScript AoC 2025 Agent Notes

This directory contains JavaScript solutions for Advent of Codex 2025 Days 1-12.

## Prerequisites
- Node.js installed (Node 20+ recommended).
- npm installed.

No external npm packages are required.

## Quick Start
From `/Users/derek/dev/derekslager/advent-of-codex-2025/javascript`:

- Run tests:
  - `npm test`
- Run one day (default input from `../resources/dayN-input.txt`):
  - `npm run run -- --day <N>`
- Run one day with custom input:
  - `npm run run -- --day <N> --input <PATH>`
- Benchmark all days:
  - `npm run bench`

## Project Layout
- `run.js`: CLI runner for a single day.
- `bench.js`: benchmark runner for all days.
- `src/index.js`: day registry (`DAYS`) and output formatting.
- `src/days/dayXX.js`: implementations for each day.
- `test/dayXX.test.js`: sample-based tests for each day.

## Implementation Conventions
- Module system: CommonJS (`require`, `module.exports`).
- Day files use zero-padded names (`day01.js` ... `day12.js`).
- Export names:
  - `solvePart1(input)`
  - `solvePart2(input)` (except Day 12; no Part 2)
- Use `BigInt` for values that can exceed `Number.MAX_SAFE_INTEGER`.
- Keep code dependency-free and fast (target: each solution under 10 seconds).

## Day-Specific Rule
- Day 12 has no Part 2. `day12.js` should export only `solvePart1`.

## How To Modify / Add Work
1. Update the relevant `src/days/dayXX.js` file.
2. Add or update `test/dayXX.test.js` using sample cases from `resources/dayXX-instructions.txt`.
3. If you add a new day module, register it in `src/index.js`.
4. Run `npm test`.
5. Run `npm run bench` and verify performance is acceptable.
6. Optionally compare outputs with another language implementation for parity.

## Notes
- `run.js` resolves default inputs relative to repo root resources (`../resources`).
- The runner prints `N/A` for Part 2 when `solvePart2` is not exported.
