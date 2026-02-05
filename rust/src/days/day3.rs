fn best_number(line: &str, k: usize) -> u128 {
    let digits: Vec<u8> = line
        .trim()
        .bytes()
        .filter(|b| b.is_ascii_digit())
        .map(|b| (b - b'0') as u8)
        .collect();
    if digits.is_empty() {
        return 0;
    }
    let n = digits.len();
    if k >= n {
        return digits
            .into_iter()
            .fold(0u128, |acc, d| acc * 10 + d as u128);
    }

    let mut remove = n - k;
    let mut stack: Vec<u8> = Vec::with_capacity(n);
    for d in digits {
        while remove > 0 {
            if let Some(&last) = stack.last() {
                if last < d {
                    stack.pop();
                    remove -= 1;
                    continue;
                }
            }
            break;
        }
        stack.push(d);
    }

    if stack.len() > k {
        stack.truncate(k);
    }

    stack
        .into_iter()
        .fold(0u128, |acc, d| acc * 10 + d as u128)
}

pub fn solve_part1(input: &str) -> u128 {
    input
        .lines()
        .filter(|line| !line.trim().is_empty())
        .map(|line| best_number(line, 2))
        .sum()
}

pub fn solve_part2(input: &str) -> u128 {
    input
        .lines()
        .filter(|line| !line.trim().is_empty())
        .map(|line| best_number(line, 12))
        .sum()
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "987654321111111\n811111111111119\n234234234234278\n818181911112111\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 357);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 3121910778619);
    }
}
