# Python Advent of Codex 2025

This directory contains Python solutions for Advent of Codex 2025 days 1-12.

## Prerequisites
- Python 3.11+ available as `python`.
- `pytest` installed to run tests.

Optional install from `python/`:
```bash
python -m pip install -e ".[dev]"
```

## Run a Day
From `python/`:
```bash
python run.py --day <N>
```

Use a custom input file:
```bash
python run.py --day <N> --input <PATH>
```

## Tests
From `python/`:
```bash
pytest
```

`tests/test_full_inputs.py` runs implemented days against full inputs and enforces the repo runtime rule (`<= 10s` per day).

## Benchmarking
From `python/`:
```bash
python bench.py --day <N> --repeats 3
python bench.py --repeats 1
```

## Project Layout
- `run.py`: CLI entrypoint used in this repo.
- `bench.py`: timing helper for implemented days.
- `src/aoc2025/days/dayNN.py`: one module per day.
- `src/aoc2025/__main__.py`: shared CLI logic.
- `tests/test_dayNN.py`: sample-based tests per day.
- `tests/test_full_inputs.py`: full-input runtime guard.

## Adding or Modifying a Day
1. Implement `src/aoc2025/days/dayNN.py`.
2. Expose `solve_part1` and `solve_part2` (except Day 12, which is part 1 only).
3. Add sample tests in `tests/test_dayNN.py`.
4. Run `pytest`.
5. Run `python run.py --day NN` and optionally `python bench.py --day NN --repeats 3`.

## Notes
- Keep solutions clear and idiomatic.
- Avoid committing caches (`__pycache__/`, `.pytest_cache/`) and local artifacts.
