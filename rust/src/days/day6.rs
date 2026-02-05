fn to_grid(input: &str) -> Vec<Vec<char>> {
    let lines: Vec<&str> = input.lines().filter(|l| !l.trim().is_empty()).collect();
    let width = lines.iter().map(|l| l.len()).max().unwrap_or(0);
    lines
        .into_iter()
        .map(|line| {
            let mut row: Vec<char> = line.chars().collect();
            if row.len() < width {
                row.resize(width, ' ');
            }
            row
        })
        .collect()
}

fn segments(grid: &[Vec<char>]) -> Vec<(usize, usize)> {
    let rows = grid.len();
    if rows == 0 {
        return Vec::new();
    }
    let cols = grid[0].len();
    let mut result = Vec::new();
    let mut c = 0usize;
    while c < cols {
        let mut all_space = true;
        for r in 0..rows {
            if grid[r][c] != ' ' {
                all_space = false;
                break;
            }
        }
        if all_space {
            c += 1;
            continue;
        }
        let start = c;
        while c < cols {
            let mut col_space = true;
            for r in 0..rows {
                if grid[r][c] != ' ' {
                    col_space = false;
                    break;
                }
            }
            if col_space {
                break;
            }
            c += 1;
        }
        let end = c - 1;
        result.push((start, end));
    }
    result
}

fn op_for_segment(grid: &[Vec<char>], start: usize, end: usize) -> char {
    let op_row = grid.len() - 1;
    for c in start..=end {
        let ch = grid[op_row][c];
        if ch != ' ' {
            return ch;
        }
    }
    panic!("missing operator");
}

fn value_part1(grid: &[Vec<char>], start: usize, end: usize) -> u128 {
    let op = op_for_segment(grid, start, end);
    let mut nums: Vec<u128> = Vec::new();
    for r in 0..grid.len() - 1 {
        let mut num: u128 = 0;
        let mut has_digit = false;
        for c in start..=end {
            let ch = grid[r][c];
            if ch.is_ascii_digit() {
                num = num * 10 + (ch as u8 - b'0') as u128;
                has_digit = true;
            }
        }
        if has_digit {
            nums.push(num);
        }
    }

    match op {
        '+' => nums.into_iter().sum(),
        '*' => nums.into_iter().fold(1u128, |acc, v| acc * v),
        _ => panic!("invalid operator: {op}"),
    }
}

fn value_part2(grid: &[Vec<char>], start: usize, end: usize) -> u128 {
    let op = op_for_segment(grid, start, end);
    let mut nums: Vec<u128> = Vec::new();
    for c in (start..=end).rev() {
        let mut num: u128 = 0;
        let mut has_digit = false;
        for r in 0..grid.len() - 1 {
            let ch = grid[r][c];
            if ch.is_ascii_digit() {
                num = num * 10 + (ch as u8 - b'0') as u128;
                has_digit = true;
            }
        }
        if has_digit {
            nums.push(num);
        }
    }

    match op {
        '+' => nums.into_iter().sum(),
        '*' => nums.into_iter().fold(1u128, |acc, v| acc * v),
        _ => panic!("invalid operator: {op}"),
    }
}

pub fn solve_part1(input: &str) -> u128 {
    let grid = to_grid(input);
    let mut total = 0u128;
    for (start, end) in segments(&grid) {
        total += value_part1(&grid, start, end);
    }
    total
}

pub fn solve_part2(input: &str) -> u128 {
    let grid = to_grid(input);
    let mut total = 0u128;
    for (start, end) in segments(&grid) {
        total += value_part2(&grid, start, end);
    }
    total
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "123 328  51 64\n 45 64  387 23\n  6 98  215 314\n*   +   *   +\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 4277556);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 3263827);
    }
}
