# Rust Advent of Codex 2025

This directory contains the Rust solutions for Advent of Codex 2025 days 1–12.

## Prerequisites
- Rust toolchain (`cargo`, `rustc`) installed.

## Run a Day
From `rust/`:
- `cargo run -- --day <N>`
- Optional custom input: `cargo run -- --day <N> --input <PATH>`

Example:
- `cargo run -- --day 6`

## Tests
From `rust/`:
- `cargo test`

## Project Layout
- `src/main.rs` is the CLI runner and dispatches by day number.
- `src/days/` contains one module per day (`dayN.rs`) plus `mod.rs` exports.
- `src/lib.rs` exposes the `days` module for tests.

## Adding or Modifying a Day
1. Create/modify `src/days/dayN.rs` with `solve_part1` and `solve_part2` (Day 12 has no part 2).
2. Export the module in `src/days/mod.rs`.
3. Add the day dispatch in `src/main.rs`.
4. Add or update tests in the day module.

## Notes
- The repo is configured without external crates to avoid network fetches during builds.
- `target/` is ignored by `rust/.gitignore`.
