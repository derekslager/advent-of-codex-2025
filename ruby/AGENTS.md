# Ruby AGENTS Guide

This file documents how to run, test, benchmark, and extend the Ruby solutions in this folder.

## Environment

- Ruby: `3.1+` recommended (project currently validated with Ruby 3.1.2).
- No external gems are required for core functionality.
- Tests use the Ruby standard library (`minitest`).

## Directory Layout

- `run.rb`: CLI runner for one day.
- `bench.rb`: micro-benchmark runner across implemented days.
- `lib/aoc2025/days.rb`: dynamic day loader.
- `lib/aoc2025/days/dayNN.rb`: solver modules (`NN` is zero-padded).
- `test/test_dayNN.rb`: sample-based tests per day.
- `test/test_full_inputs.rb`: performance guard on full inputs.
- `test/test_all.rb`: test entrypoint that loads all test files.

## Run

From repo root:

```bash
cd ruby
ruby run.rb --day 1
```

With a custom input:

```bash
cd ruby
ruby run.rb --day 1 --input ../resources/day1-input.txt
```

## Test

Run all tests:

```bash
cd ruby
ruby -Ilib:test test/test_all.rb
```

Run one test file:

```bash
cd ruby
ruby -Ilib:test test/test_day07.rb
```

## Benchmark

Default repeats: `5`

```bash
cd ruby
ruby bench.rb
```

Override repeats:

```bash
cd ruby
REPEATS=10 ruby bench.rb
```

## Adding a New Day

1. Add solver file:
   - `lib/aoc2025/days/day13.rb` (example).
   - Module name must match: `Aoc2025::Days::Day13`.
   - Expose `solve_part1(input)`.
   - Expose `solve_part2(input)` unless the puzzle day has no part 2.

2. Add sample tests:
   - `test/test_day13.rb`.
   - Include sample input from the day instructions.
   - Validate expected sample outputs.

3. Verify:
   - `ruby -Ilib:test test/test_all.rb`
   - `ruby run.rb --day 13`

## Modifying Existing Days

- Keep parsing and solving logic inside the corresponding `dayNN.rb`.
- Prefer pure functions and avoid global mutable state.
- Preserve return types as integers (Ruby `Integer` handles big values).
- Keep runtime under 10 seconds for full-input solve (part1 + part2), consistent with repository rules.

## Conventions

- `# frozen_string_literal: true` at top of Ruby files.
- Keep code concise and idiomatic.
- Avoid adding non-standard gem dependencies unless truly necessary.
- Day 12 has only part 1; runner should report part 2 as `N/A`.
