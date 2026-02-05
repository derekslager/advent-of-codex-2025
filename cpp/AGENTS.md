# C++ Agent Guide

This directory contains Advent of Codex 2025 C++ solutions for Days 1-12.

## Goals

- Keep solutions correct, readable, and fast.
- Keep each day independently testable.
- Do not use puzzle answer values from instructions to drive logic.
- Respect rule: Day 12 has Part 1 only.

## Project Layout

- `cpp/CMakeLists.txt`: build graph for library, CLI, and per-day tests.
- `cpp/include/aoc/days/dayN.hpp`: public solver declarations per day.
- `cpp/src/days/dayN.cpp`: day implementations.
- `cpp/src/main.cpp`: CLI entrypoint and day dispatch.
- `cpp/tests/dayN_tests.cpp`: sample-based tests for each day.
- `resources/dayN-input.txt`: puzzle input files (outside this directory).

## Build And Run

Run from repo root (`/Users/derek/dev/derekslager/advent-of-codex-2025`):

```bash
cmake -S cpp -B cpp/build -DCMAKE_BUILD_TYPE=Release
cmake --build cpp/build
ctest --test-dir cpp/build --output-on-failure
./cpp/build/aoc2025 --day 1
```

Run all implemented days quickly:

```bash
for d in {1..12}; do ./cpp/build/aoc2025 --day "$d"; done
```

## Adding Or Modifying A Day

1. Create or edit `cpp/include/aoc/days/dayN.hpp`.
- Use explicit integer widths (`std::uint64_t`, `__int128`, `unsigned __int128`) matching problem scale.

2. Create or edit `cpp/src/days/dayN.cpp`.
- Keep parsing and solving logic local to the day file.
- Prefer deterministic algorithms and avoid expensive brute force unless bounded.

3. Create or edit `cpp/tests/dayN_tests.cpp`.
- Use puzzle samples and focused edge cases.
- Keep tests standalone with `assert` in `main()`.

4. Wire day into build in `cpp/CMakeLists.txt`.
- Add source file to `aoc2025_lib`.
- Add a dedicated `aoc2025_dayN_tests` target.
- Register with `add_test`.

5. Wire day into CLI in `cpp/src/main.cpp`.
- Add include for the new header.
- Add `case N` dispatch.
- For Day 12, print `Part 2: N/A`.

6. Rebuild and verify.

```bash
cmake --build cpp/build
ctest --test-dir cpp/build --output-on-failure
./cpp/build/aoc2025 --day N
```

## Conventions

- Language standard is C++20.
- Warnings enabled: `-Wall -Wextra -Wpedantic`.
- Default input path resolves common working directories; `--input` overrides it.
- Build artifacts live under `cpp/build/` and should not be committed.
- Keep commits scoped to C++ files when working in this directory.

## Performance Expectations

- Each day should run well under 10 seconds on puzzle input.
- Validate by running `./cpp/build/aoc2025 --day N` after changes.
