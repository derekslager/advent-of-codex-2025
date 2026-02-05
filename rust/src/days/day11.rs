use std::collections::HashMap;

fn parse_graph(input: &str) -> (Vec<Vec<usize>>, HashMap<String, usize>) {
    let mut entries: Vec<(String, Vec<String>)> = Vec::new();
    let mut names: Vec<String> = Vec::new();

    for line in input.lines() {
        let line = line.trim();
        if line.is_empty() {
            continue;
        }
        let mut parts = line.split(':');
        let name = parts.next().unwrap().trim().to_string();
        let outputs = parts
            .next()
            .unwrap_or("")
            .split_whitespace()
            .map(|s| s.trim().to_string())
            .collect::<Vec<_>>();
        entries.push((name.clone(), outputs.clone()));
        names.push(name);
        for out in outputs {
            names.push(out);
        }
    }

    names.sort();
    names.dedup();
    let mut index: HashMap<String, usize> = HashMap::new();
    for (i, name) in names.iter().enumerate() {
        index.insert(name.clone(), i);
    }

    let mut adj = vec![Vec::new(); names.len()];
    for (name, outputs) in entries {
        let from = index[&name];
        for out in outputs {
            let to = index[&out];
            adj[from].push(to);
        }
    }

    (adj, index)
}

fn count_paths(
    node: usize,
    target: usize,
    adj: &[Vec<usize>],
    memo: &mut HashMap<usize, u128>,
) -> u128 {
    if node == target {
        return 1;
    }
    if let Some(&value) = memo.get(&node) {
        return value;
    }
    let mut total = 0u128;
    for &next in &adj[node] {
        total += count_paths(next, target, adj, memo);
    }
    memo.insert(node, total);
    total
}

fn count_paths_with_flags(
    node: usize,
    target: usize,
    adj: &[Vec<usize>],
    dac: usize,
    fft: usize,
    flags: u8,
    memo: &mut HashMap<(usize, u8), u128>,
) -> u128 {
    let mut flags = flags;
    if node == dac {
        flags |= 1;
    }
    if node == fft {
        flags |= 2;
    }
    if node == target {
        return if flags == 3 { 1 } else { 0 };
    }
    if let Some(&value) = memo.get(&(node, flags)) {
        return value;
    }
    let mut total = 0u128;
    for &next in &adj[node] {
        total += count_paths_with_flags(next, target, adj, dac, fft, flags, memo);
    }
    memo.insert((node, flags), total);
    total
}

pub fn solve_part1(input: &str) -> u128 {
    let (adj, index) = parse_graph(input);
    let start = index["you"];
    let target = index["out"];
    let mut memo = HashMap::new();
    count_paths(start, target, &adj, &mut memo)
}

pub fn solve_part2(input: &str) -> u128 {
    let (adj, index) = parse_graph(input);
    let start = index["svr"];
    let target = index["out"];
    let dac = index["dac"];
    let fft = index["fft"];
    let mut memo = HashMap::new();
    count_paths_with_flags(start, target, &adj, dac, fft, 0, &mut memo)
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE1: &str = "aaa: you hhh\nyou: bbb ccc\nbbb: ddd eee\nccc: ddd eee fff\nddd: ggg\neee: out\nfff: out\nggg: out\nhhh: ccc fff iii\niii: out\n";

    const SAMPLE2: &str = "svr: aaa bbb\naaa: fft\nfft: ccc\nbbb: tty\ntty: ccc\nccc: ddd eee\nddd: hub\nhub: fff\neee: dac\ndac: fff\nfff: ggg hhh\nggg: out\nhhh: out\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE1), 5);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE2), 2);
    }
}
