# Clojure AoC 2025 Agent Notes

## Overview
This folder contains Clojure solutions for Advent of Code 2025 (Days 1–12).
Each day has:
- `src/aoc2025/dayXX.clj` for implementation
- `test/aoc2025/dayXX_test.clj` for example-based tests

Day 12 has no Part 2 per puzzle rules.

## Prerequisites
- Clojure CLI (`clj`) installed
- Java runtime available

On this machine, Java is installed at:
`/opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home`

If `clj` can’t find Java, set `JAVA_HOME`:
```
export JAVA_HOME=/opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home
```

## Running
From `clojure/`:

Run a specific day (replace XX):
```
clj -M -m aoc2025.dayXX
```

Run all tests:
```
clj -M:test
```

Note: `clj -M:test` runs all day tests via `test/aoc2025/runner.clj`.

## Performance Notes
- Day 8 generates all pairwise edges for 1000 points (O(n^2)).
- Day 9 uses a compressed-grid prefix approach for Part 2; sample is fast.
- Day 10 Part 2 solves integer systems via RREF and bounded search.
- Day 12 uses exact-cover (Algorithm X) for small regions (<= 64 cells); sample can be slow but is tractable.

If tests become slow, run an individual test namespace:
```
clj -M -e "(require 'aoc2025.day12-test) (clojure.test/run-tests 'aoc2025.day12-test)"
```

## Adding New Days / Modifying
- Create `src/aoc2025/dayXX.clj` and `test/aoc2025/dayXX_test.clj`.
- Add tests with the sample input from `resources/dayXX-instructions.txt`.
- Keep solutions under 10 seconds per puzzle rules.
- Use only ASCII unless a file already contains Unicode.

## Repository Conventions
- Use `clojure/.gitignore` (already includes `.cpcache/` and `.nrepl-port`).
- Avoid checking in tool caches or editor artifacts.
