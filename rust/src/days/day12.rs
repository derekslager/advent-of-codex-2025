use std::collections::{HashMap, HashSet};

#[derive(Clone)]
struct Shape {
    cells: Vec<(i32, i32)>,
    area: usize,
}

fn parse_input(input: &str) -> (Vec<Shape>, Vec<(usize, usize, Vec<usize>)>) {
    let mut lines = input.lines().map(|l| l.trim()).peekable();
    let mut shapes: Vec<Shape> = Vec::new();

    while let Some(line) = lines.peek().copied() {
        if line.is_empty() {
            lines.next();
            continue;
        }
        if line.contains('x') {
            break;
        }
        if line.ends_with(':') {
            lines.next();
            let mut cells = Vec::new();
            for y in 0..3 {
                if let Some(row) = lines.next() {
                    for (x, ch) in row.chars().enumerate() {
                        if ch == '#' {
                            cells.push((x as i32, y as i32));
                        }
                    }
                }
            }
            let area = cells.len();
            shapes.push(Shape { cells, area });
        } else {
            lines.next();
        }
    }

    let mut regions = Vec::new();
    for line in lines {
        if line.is_empty() {
            continue;
        }
        let mut parts = line.split(':');
        let size = parts.next().unwrap();
        let counts_str = parts.next().unwrap_or("");
        let mut size_parts = size.split('x');
        let w: usize = size_parts.next().unwrap().parse().unwrap();
        let h: usize = size_parts.next().unwrap().parse().unwrap();
        let counts: Vec<usize> = counts_str
            .split_whitespace()
            .map(|s| s.parse::<usize>().unwrap())
            .collect();
        regions.push((w, h, counts));
    }

    (shapes, regions)
}

fn rotate_cells(cells: &[(i32, i32)]) -> Vec<(i32, i32)> {
    cells.iter().map(|&(x, y)| (2 - y, x)).collect()
}

fn flip_cells(cells: &[(i32, i32)]) -> Vec<(i32, i32)> {
    cells.iter().map(|&(x, y)| (2 - x, y)).collect()
}

fn normalize(cells: &[(i32, i32)]) -> Vec<(i32, i32)> {
    let min_x = cells.iter().map(|(x, _)| *x).min().unwrap_or(0);
    let min_y = cells.iter().map(|(_, y)| *y).min().unwrap_or(0);
    let mut out: Vec<(i32, i32)> = cells.iter().map(|&(x, y)| (x - min_x, y - min_y)).collect();
    out.sort();
    out
}

fn variants(shape: &Shape) -> Vec<Vec<(i32, i32)>> {
    let mut seen: HashSet<Vec<(i32, i32)>> = HashSet::new();
    let mut current = shape.cells.clone();
    for _ in 0..4 {
        let norm = normalize(&current);
        seen.insert(norm.clone());
        seen.insert(normalize(&flip_cells(&current)));
        current = rotate_cells(&current);
    }
    seen.into_iter().collect()
}

fn can_fit_exact(w: usize, h: usize, shapes: &[Shape], counts: &[usize]) -> bool {
    let area = w * h;
    if area > 64 {
        return false;
    }
    let mut pieces = Vec::new();
    for (idx, &count) in counts.iter().enumerate() {
        for _ in 0..count {
            pieces.push(idx);
        }
    }
    if pieces.is_empty() {
        return true;
    }
    if pieces.len() > 12 {
        return false;
    }

    let mut placements: Vec<Vec<u64>> = Vec::new();
    for shape in shapes {
        let mut masks = Vec::new();
        for variant in variants(shape) {
            let max_x = variant.iter().map(|(x, _)| *x).max().unwrap_or(0) as usize;
            let max_y = variant.iter().map(|(_, y)| *y).max().unwrap_or(0) as usize;
            if max_x + 1 > w || max_y + 1 > h {
                continue;
            }
            for y in 0..=(h - max_y - 1) {
                for x in 0..=(w - max_x - 1) {
                    let mut mask = 0u64;
                    for (dx, dy) in &variant {
                        let cx = x as i32 + dx;
                        let cy = y as i32 + dy;
                        let bit = (cy as usize) * w + (cx as usize);
                        mask |= 1u64 << bit;
                    }
                    masks.push(mask);
                }
            }
        }
        masks.sort();
        masks.dedup();
        placements.push(masks);
    }

    pieces.sort_by_key(|&idx| placements[idx].len());
    let mut memo: HashMap<(usize, u64), bool> = HashMap::new();

    fn dfs(
        idx: usize,
        pieces: &[usize],
        placements: &[Vec<u64>],
        occupied: u64,
        memo: &mut HashMap<(usize, u64), bool>,
    ) -> bool {
        if idx == pieces.len() {
            return true;
        }
        if let Some(&cached) = memo.get(&(idx, occupied)) {
            return cached;
        }
        let shape_idx = pieces[idx];
        for &mask in &placements[shape_idx] {
            if occupied & mask == 0 {
                if dfs(idx + 1, pieces, placements, occupied | mask, memo) {
                    memo.insert((idx, occupied), true);
                    return true;
                }
            }
        }
        memo.insert((idx, occupied), false);
        false
    }

    dfs(0, &pieces, &placements, 0, &mut memo)
}

pub fn solve_part1(input: &str) -> u64 {
    let (shapes, regions) = parse_input(input);
    let mut count = 0u64;
    for (w, h, counts) in regions {
        let total_area: usize = counts
            .iter()
            .enumerate()
            .map(|(i, &c)| c * shapes[i].area)
            .sum();
        let fits = if w * h <= 64 && counts.iter().sum::<usize>() <= 12 {
            can_fit_exact(w, h, &shapes, &counts)
        } else {
            total_area <= w * h
        };
        if fits {
            count += 1;
        }
    }
    count
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "0:\n###\n##.\n##.\n\n1:\n###\n##.\n.##\n\n2:\n.##\n###\n##.\n\n3:\n##.\n###\n##.\n\n4:\n###\n#..\n###\n\n5:\n###\n.#.\n###\n\n4x4: 0 0 0 0 2 0\n12x5: 1 0 1 0 2 2\n12x5: 1 0 1 0 3 2\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 2);
    }
}
