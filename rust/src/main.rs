use std::env;
use std::fs;
use std::path::PathBuf;
use std::time::Instant;

use rust::days;

struct Args {
    day: u8,
    input: Option<PathBuf>,
}

fn print_usage() {
    eprintln!("Usage: cargo run -- --day <N> [--input <PATH>]");
}

fn parse_args() -> Result<Args, String> {
    let mut day: Option<u8> = None;
    let mut input: Option<PathBuf> = None;

    let mut args = env::args().skip(1);
    while let Some(arg) = args.next() {
        match arg.as_str() {
            "-d" | "--day" => {
                let value = args.next().ok_or("missing value for --day")?;
                let parsed: u8 = value.parse().map_err(|_| "invalid --day value")?;
                day = Some(parsed);
            }
            "-i" | "--input" => {
                let value = args.next().ok_or("missing value for --input")?;
                input = Some(PathBuf::from(value));
            }
            "-h" | "--help" => {
                print_usage();
                return Err(String::new());
            }
            other => return Err(format!("unknown arg: {other}")),
        }
    }

    let day = day.ok_or("--day is required")?;
    Ok(Args { day, input })
}

fn main() -> Result<(), Box<dyn std::error::Error>> {
    let args = match parse_args() {
        Ok(args) => args,
        Err(msg) if msg.is_empty() => return Ok(()),
        Err(msg) => {
            print_usage();
            return Err(msg.into());
        }
    };

    let input_path = args
        .input
        .unwrap_or_else(|| PathBuf::from(format!("../resources/day{}-input.txt", args.day)));
    let input = fs::read_to_string(&input_path)
        .map_err(|err| format!("failed to read {}: {err}", input_path.display()))?;

    match args.day {
        1 => {
            let start = Instant::now();
            let part1 = days::day1::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day1::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        2 => {
            let start = Instant::now();
            let part1 = days::day2::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day2::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        3 => {
            let start = Instant::now();
            let part1 = days::day3::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day3::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        4 => {
            let start = Instant::now();
            let part1 = days::day4::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day4::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        5 => {
            let start = Instant::now();
            let part1 = days::day5::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day5::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        6 => {
            let start = Instant::now();
            let part1 = days::day6::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day6::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        7 => {
            let start = Instant::now();
            let part1 = days::day7::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day7::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        8 => {
            let start = Instant::now();
            let part1 = days::day8::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day8::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        9 => {
            let start = Instant::now();
            let part1 = days::day9::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day9::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        10 => {
            let start = Instant::now();
            let part1 = days::day10::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day10::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        11 => {
            let start = Instant::now();
            let part1 = days::day11::solve_part1(&input);
            let dur1 = start.elapsed();

            let start = Instant::now();
            let part2 = days::day11::solve_part2(&input);
            let dur2 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: {part2} ({dur2:?})");
        }
        12 => {
            let start = Instant::now();
            let part1 = days::day12::solve_part1(&input);
            let dur1 = start.elapsed();

            println!("Part 1: {part1} ({dur1:?})");
            println!("Part 2: N/A");
        }
        _ => return Err(format!("day {} not implemented yet", args.day).into()),
    }

    Ok(())
}
