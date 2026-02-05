use std::collections::HashSet;

fn parse_ranges(input: &str) -> Vec<(u64, u64)> {
    input
        .split(|c: char| c == ',' || c.is_whitespace())
        .filter(|s| !s.trim().is_empty())
        .map(|s| {
            let mut it = s.trim().split('-');
            let a: u64 = it
                .next()
                .expect("missing range start")
                .parse()
                .expect("invalid range start");
            let b: u64 = it
                .next()
                .expect("missing range end")
                .parse()
                .expect("invalid range end");
            if a <= b { (a, b) } else { (b, a) }
        })
        .collect()
}

fn max_digits(ranges: &[(u64, u64)]) -> usize {
    let mut max_value = 0u64;
    for &(a, b) in ranges {
        max_value = max_value.max(a).max(b);
    }
    max_value.to_string().len().max(1)
}

fn build_repeated_numbers(max_digits: usize, exact_reps: Option<usize>) -> Vec<u64> {
    let mut pow10: Vec<u128> = Vec::with_capacity(max_digits + 1);
    pow10.push(1);
    for i in 1..=max_digits {
        pow10.push(pow10[i - 1] * 10);
    }

    let mut set: HashSet<u64> = HashSet::new();
    for d in 1..=max_digits {
        let t_min = 2usize;
        let t_max = max_digits / d;
        if t_max < t_min {
            continue;
        }
        let reps: Vec<usize> = match exact_reps {
            Some(exact) => {
                if exact < t_min || exact > t_max {
                    continue;
                }
                vec![exact]
            }
            None => (t_min..=t_max).collect(),
        };

        let start = pow10[d - 1] as u64;
        let end = (pow10[d] - 1) as u64;
        for p in start..=end {
            for &t in &reps {
                let mut n: u128 = 0;
                let block = pow10[d];
                for _ in 0..t {
                    n = n * block + p as u128;
                }
                if n <= u64::MAX as u128 {
                    set.insert(n as u64);
                }
            }
        }
    }

    let mut values: Vec<u64> = set.into_iter().collect();
    values.sort_unstable();
    values
}

fn lower_bound(values: &[u64], target: u64) -> usize {
    let mut lo = 0usize;
    let mut hi = values.len();
    while lo < hi {
        let mid = (lo + hi) / 2;
        if values[mid] < target {
            lo = mid + 1;
        } else {
            hi = mid;
        }
    }
    lo
}

fn upper_bound(values: &[u64], target: u64) -> usize {
    let mut lo = 0usize;
    let mut hi = values.len();
    while lo < hi {
        let mid = (lo + hi) / 2;
        if values[mid] <= target {
            lo = mid + 1;
        } else {
            hi = mid;
        }
    }
    lo
}

fn sum_for_ranges(values: &[u64], ranges: &[(u64, u64)]) -> u128 {
    let mut prefix: Vec<u128> = Vec::with_capacity(values.len() + 1);
    prefix.push(0);
    for &v in values {
        let last = *prefix.last().expect("prefix not empty");
        prefix.push(last + v as u128);
    }

    let mut total: u128 = 0;
    for &(l, r) in ranges {
        let lo = lower_bound(values, l);
        let hi = upper_bound(values, r);
        total += prefix[hi] - prefix[lo];
    }
    total
}

pub fn solve_part1(input: &str) -> u128 {
    let ranges = parse_ranges(input);
    let digits = max_digits(&ranges);
    let values = build_repeated_numbers(digits, Some(2));
    sum_for_ranges(&values, &ranges)
}

pub fn solve_part2(input: &str) -> u128 {
    let ranges = parse_ranges(input);
    let digits = max_digits(&ranges);
    let values = build_repeated_numbers(digits, None);
    sum_for_ranges(&values, &ranges)
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "11-22,95-115,998-1012,1188511880-1188511890,222220-222224,\n\
1698522-1698528,446443-446449,38593856-38593862,565653-565659,\n\
824824821-824824827,2121212118-2121212124";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 1227775554);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 4174379265);
    }
}
