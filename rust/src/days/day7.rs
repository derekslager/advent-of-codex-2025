use std::collections::{HashMap, HashSet, VecDeque};

fn parse_grid(input: &str) -> (Vec<Vec<char>>, usize, usize) {
    let lines: Vec<&str> = input.lines().filter(|l| !l.trim().is_empty()).collect();
    let width = lines.iter().map(|l| l.len()).max().unwrap_or(0);
    let mut grid: Vec<Vec<char>> = Vec::new();
    let mut sr = 0usize;
    let mut sc = 0usize;
    for (r, line) in lines.into_iter().enumerate() {
        let mut row: Vec<char> = line.chars().collect();
        if let Some(c) = row.iter().position(|&ch| ch == 'S') {
            sr = r;
            sc = c;
        }
        if row.len() < width {
            row.resize(width, ' ');
        }
        grid.push(row);
    }
    (grid, sr, sc)
}

pub fn solve_part1(input: &str) -> u64 {
    let (grid, sr, sc) = parse_grid(input);
    if grid.is_empty() {
        return 0;
    }
    let rows = grid.len();
    let cols = grid[0].len();

    let mut splits = 0u64;
    let mut positions: HashSet<usize> = HashSet::new();
    positions.insert(sc);

    for r in (sr + 1)..rows {
        if positions.is_empty() {
            break;
        }
        let mut queue: VecDeque<usize> = positions.iter().copied().collect();
        let mut seen: HashSet<usize> = HashSet::new();
        let mut next_positions: HashSet<usize> = HashSet::new();

        while let Some(c) = queue.pop_front() {
            if c >= cols || !seen.insert(c) {
                continue;
            }
            let cell = grid[r][c];
            if cell == '^' {
                splits += 1;
                if c > 0 {
                    queue.push_back(c - 1);
                }
                if c + 1 < cols {
                    queue.push_back(c + 1);
                }
            } else {
                next_positions.insert(c);
            }
        }

        positions = next_positions;
    }

    splits
}

fn process_row(
    grid: &[Vec<char>],
    row: usize,
    counts_in: HashMap<usize, u128>,
    total_exits: &mut u128,
) -> HashMap<usize, u128> {
    let cols = grid[0].len();
    let mut pending = counts_in;
    let mut queue: VecDeque<usize> = pending.keys().copied().collect();
    let mut next: HashMap<usize, u128> = HashMap::new();

    while let Some(c) = queue.pop_front() {
        let count = match pending.remove(&c) {
            Some(v) => v,
            None => continue,
        };
        if c >= cols {
            continue;
        }
        let cell = grid[row][c];
        if cell == '^' {
            let left = c as i32 - 1;
            let right = c as i32 + 1;
            for dest in [left, right] {
                if dest < 0 || dest >= cols as i32 {
                    *total_exits += count;
                } else {
                    let entry = pending.entry(dest as usize).or_insert(0);
                    let was_zero = *entry == 0;
                    *entry += count;
                    if was_zero {
                        queue.push_back(dest as usize);
                    }
                }
            }
        } else {
            let entry = next.entry(c).or_insert(0);
            *entry += count;
        }
    }

    next
}

pub fn solve_part2(input: &str) -> u128 {
    let (grid, sr, sc) = parse_grid(input);
    if grid.is_empty() {
        return 0;
    }
    let rows = grid.len();
    let mut counts: HashMap<usize, u128> = HashMap::new();
    counts.insert(sc, 1);
    let mut total_exits = 0u128;

    for r in (sr + 1)..rows {
        if counts.is_empty() {
            break;
        }
        counts = process_row(&grid, r, counts, &mut total_exits);
    }

    for count in counts.values() {
        total_exits += *count;
    }

    total_exits
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = ".......S.......\n...............\n.......^.......\n...............\n......^.^......\n...............\n.....^.^.^.....\n...............\n....^.^...^....\n...............\n...^.^...^.^...\n...............\n..^...^.....^..\n...............\n.^.^.^.^.^...^.\n...............\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 21);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 40);
    }
}
