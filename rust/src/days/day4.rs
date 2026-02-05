use std::collections::VecDeque;

fn parse_grid(input: &str) -> Vec<Vec<bool>> {
    input
        .lines()
        .filter(|line| !line.trim().is_empty())
        .map(|line| line.trim().bytes().map(|b| b == b'@').collect())
        .collect()
}

fn neighbor_counts(grid: &[Vec<bool>]) -> Vec<Vec<u8>> {
    let rows = grid.len();
    let cols = grid.first().map(|r| r.len()).unwrap_or(0);
    let mut counts = vec![vec![0u8; cols]; rows];
    let deltas = [
        (-1i32, -1i32),
        (-1, 0),
        (-1, 1),
        (0, -1),
        (0, 1),
        (1, -1),
        (1, 0),
        (1, 1),
    ];
    for r in 0..rows {
        for c in 0..cols {
            if !grid[r][c] {
                continue;
            }
            let mut count = 0u8;
            for (dr, dc) in deltas {
                let nr = r as i32 + dr;
                let nc = c as i32 + dc;
                if nr >= 0
                    && nc >= 0
                    && (nr as usize) < rows
                    && (nc as usize) < cols
                    && grid[nr as usize][nc as usize]
                {
                    count += 1;
                }
            }
            counts[r][c] = count;
        }
    }
    counts
}

pub fn solve_part1(input: &str) -> u64 {
    let grid = parse_grid(input);
    let counts = neighbor_counts(&grid);
    let mut accessible = 0u64;
    for r in 0..grid.len() {
        for c in 0..grid[r].len() {
            if grid[r][c] && counts[r][c] < 4 {
                accessible += 1;
            }
        }
    }
    accessible
}

pub fn solve_part2(input: &str) -> u64 {
    let mut grid = parse_grid(input);
    let rows = grid.len();
    let cols = grid.first().map(|r| r.len()).unwrap_or(0);
    let mut counts = neighbor_counts(&grid);
    let deltas = [
        (-1i32, -1i32),
        (-1, 0),
        (-1, 1),
        (0, -1),
        (0, 1),
        (1, -1),
        (1, 0),
        (1, 1),
    ];

    let mut queue: VecDeque<(usize, usize)> = VecDeque::new();
    for r in 0..rows {
        for c in 0..cols {
            if grid[r][c] && counts[r][c] < 4 {
                queue.push_back((r, c));
            }
        }
    }

    let mut removed = 0u64;
    while let Some((r, c)) = queue.pop_front() {
        if !grid[r][c] {
            continue;
        }
        if counts[r][c] >= 4 {
            continue;
        }
        grid[r][c] = false;
        removed += 1;
        for (dr, dc) in deltas {
            let nr = r as i32 + dr;
            let nc = c as i32 + dc;
            if nr >= 0 && nc >= 0 && (nr as usize) < rows && (nc as usize) < cols {
                let ur = nr as usize;
                let uc = nc as usize;
                if grid[ur][uc] {
                    counts[ur][uc] = counts[ur][uc].saturating_sub(1);
                    if counts[ur][uc] < 4 {
                        queue.push_back((ur, uc));
                    }
                }
            }
        }
    }

    removed
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "..@@.@@@@.\n@@@.@.@.@@\n@@@@@.@.@@\n@.@@@@..@.\n@@.@@@@.@@\n.@@@@@@@.@\n.@.@.@.@@@\n@.@@@.@@@@\n.@@@@@@@@.\n@.@.@@@.@.\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 13);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 43);
    }
}
