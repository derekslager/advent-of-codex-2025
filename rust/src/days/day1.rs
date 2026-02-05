#[derive(Clone, Copy)]
enum Dir {
    Left,
    Right,
}

fn parse(input: &str) -> Vec<(Dir, u32)> {
    input
        .lines()
        .filter_map(|line| {
            let line = line.trim();
            if line.is_empty() {
                return None;
            }
            let (dir_str, dist_str) = line.split_at(1);
            let dir = match dir_str.as_bytes()[0] {
                b'L' => Dir::Left,
                b'R' => Dir::Right,
                _ => panic!("invalid direction: {dir_str}"),
            };
            let dist: u32 = dist_str.parse().expect("invalid distance");
            Some((dir, dist))
        })
        .collect()
}

pub fn solve_part1(input: &str) -> u64 {
    let mut pos: i64 = 50;
    let mut hits = 0u64;
    for (dir, dist) in parse(input) {
        let delta = match dir {
            Dir::Left => -(dist as i64),
            Dir::Right => dist as i64,
        };
        pos = (pos + delta).rem_euclid(100);
        if pos == 0 {
            hits += 1;
        }
    }
    hits
}

pub fn solve_part2(input: &str) -> u64 {
    let mut pos: i64 = 50;
    let mut hits = 0u64;
    for (dir, dist) in parse(input) {
        let dist = dist as i64;
        let k = match dir {
            Dir::Left => pos.rem_euclid(100),
            Dir::Right => (100 - pos).rem_euclid(100),
        };
        let first = if k == 0 { 100 } else { k };
        if dist >= first {
            hits += 1 + ((dist - first) / 100) as u64;
        }
        let delta = match dir {
            Dir::Left => -dist,
            Dir::Right => dist,
        };
        pos = (pos + delta).rem_euclid(100);
    }
    hits
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "L68\nL30\nR48\nL5\nR60\nL55\nL1\nL99\nR14\nL82\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 3);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 6);
    }

    #[test]
    fn part2_large_rotation() {
        assert_eq!(solve_part2("R1000\n"), 10);
    }
}
