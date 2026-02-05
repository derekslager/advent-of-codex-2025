fn parse_input(input: &str) -> (Vec<(u64, u64)>, Vec<u64>) {
    let mut ranges = Vec::new();
    let mut ids = Vec::new();
    let mut in_ranges = true;
    for line in input.lines() {
        let line = line.trim();
        if line.is_empty() {
            in_ranges = false;
            continue;
        }
        if in_ranges {
            let mut it = line.split('-');
            let start: u64 = it
                .next()
                .expect("missing range start")
                .parse()
                .expect("invalid range start");
            let end: u64 = it
                .next()
                .expect("missing range end")
                .parse()
                .expect("invalid range end");
            if start <= end {
                ranges.push((start, end));
            } else {
                ranges.push((end, start));
            }
        } else {
            let id: u64 = line.parse().expect("invalid id");
            ids.push(id);
        }
    }
    (ranges, ids)
}

fn merge_ranges(mut ranges: Vec<(u64, u64)>) -> Vec<(u64, u64)> {
    if ranges.is_empty() {
        return ranges;
    }
    ranges.sort_by_key(|&(s, _)| s);
    let mut merged = Vec::with_capacity(ranges.len());
    let mut current = ranges[0];
    for (start, end) in ranges.into_iter().skip(1) {
        if start <= current.1 + 1 {
            if end > current.1 {
                current.1 = end;
            }
        } else {
            merged.push(current);
            current = (start, end);
        }
    }
    merged.push(current);
    merged
}

fn is_fresh(merged: &[(u64, u64)], id: u64) -> bool {
    let mut lo = 0usize;
    let mut hi = merged.len();
    while lo < hi {
        let mid = (lo + hi) / 2;
        let (start, end) = merged[mid];
        if id < start {
            hi = mid;
        } else if id > end {
            lo = mid + 1;
        } else {
            return true;
        }
    }
    false
}

pub fn solve_part1(input: &str) -> u64 {
    let (ranges, ids) = parse_input(input);
    let merged = merge_ranges(ranges);
    ids.into_iter().filter(|&id| is_fresh(&merged, id)).count() as u64
}

pub fn solve_part2(input: &str) -> u128 {
    let (ranges, _) = parse_input(input);
    let merged = merge_ranges(ranges);
    merged
        .into_iter()
        .map(|(start, end)| (end - start + 1) as u128)
        .sum()
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "3-5\n10-14\n16-20\n12-18\n\n1\n5\n8\n11\n17\n32\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 3);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 14);
    }
}
