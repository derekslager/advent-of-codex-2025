use std::fs;
use std::time::{Duration, Instant};

use rust::days;

fn read_input(day: u8) -> String {
    let path = format!("../resources/day{}-input.txt", day);
    fs::read_to_string(&path).unwrap_or_else(|err| panic!("failed to read {path}: {err}"))
}

fn assert_fast(start: Instant, label: &str) {
    let elapsed = start.elapsed();
    let limit = Duration::from_secs(2);
    assert!(
        elapsed <= limit,
        "{label} took {elapsed:?}, exceeds {limit:?}"
    );
}

#[test]
fn day1_full_input() {
    let input = read_input(1);
    let start = Instant::now();
    let _p1 = days::day1::solve_part1(&input);
    let _p2 = days::day1::solve_part2(&input);
    assert_fast(start, "day1");
}

#[test]
fn day2_full_input() {
    let input = read_input(2);
    let start = Instant::now();
    let _p1 = days::day2::solve_part1(&input);
    let _p2 = days::day2::solve_part2(&input);
    assert_fast(start, "day2");
}

#[test]
fn day3_full_input() {
    let input = read_input(3);
    let start = Instant::now();
    let _p1 = days::day3::solve_part1(&input);
    let _p2 = days::day3::solve_part2(&input);
    assert_fast(start, "day3");
}

#[test]
fn day4_full_input() {
    let input = read_input(4);
    let start = Instant::now();
    let _p1 = days::day4::solve_part1(&input);
    let _p2 = days::day4::solve_part2(&input);
    assert_fast(start, "day4");
}

#[test]
fn day5_full_input() {
    let input = read_input(5);
    let start = Instant::now();
    let _p1 = days::day5::solve_part1(&input);
    let _p2 = days::day5::solve_part2(&input);
    assert_fast(start, "day5");
}

#[test]
fn day6_full_input() {
    let input = read_input(6);
    let start = Instant::now();
    let _p1 = days::day6::solve_part1(&input);
    let _p2 = days::day6::solve_part2(&input);
    assert_fast(start, "day6");
}

#[test]
fn day7_full_input() {
    let input = read_input(7);
    let start = Instant::now();
    let _p1 = days::day7::solve_part1(&input);
    let _p2 = days::day7::solve_part2(&input);
    assert_fast(start, "day7");
}

#[test]
fn day8_full_input() {
    let input = read_input(8);
    let start = Instant::now();
    let _p1 = days::day8::solve_part1(&input);
    let _p2 = days::day8::solve_part2(&input);
    assert_fast(start, "day8");
}

#[test]
fn day9_full_input() {
    let input = read_input(9);
    let start = Instant::now();
    let _p1 = days::day9::solve_part1(&input);
    let _p2 = days::day9::solve_part2(&input);
    assert_fast(start, "day9");
}

#[test]
fn day10_full_input() {
    let input = read_input(10);
    let start = Instant::now();
    let _p1 = days::day10::solve_part1(&input);
    let _p2 = days::day10::solve_part2(&input);
    assert_fast(start, "day10");
}

#[test]
fn day11_full_input() {
    let input = read_input(11);
    let start = Instant::now();
    let _p1 = days::day11::solve_part1(&input);
    let _p2 = days::day11::solve_part2(&input);
    assert_fast(start, "day11");
}

#[test]
fn day12_full_input() {
    let input = read_input(12);
    let start = Instant::now();
    let _p1 = days::day12::solve_part1(&input);
    assert_fast(start, "day12");
}
