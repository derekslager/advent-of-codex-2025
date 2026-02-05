#[derive(Clone, Copy, Debug, PartialEq, Eq)]
struct Frac {
    num: i128,
    den: i128,
}

impl Frac {
    fn new(num: i128, den: i128) -> Self {
        if num == 0 {
            return Self { num: 0, den: 1 };
        }
        let mut num = num;
        let mut den = den;
        if den < 0 {
            num = -num;
            den = -den;
        }
        let g = gcd(num.abs(), den);
        Self {
            num: num / g,
            den: den / g,
        }
    }

    fn from_int(value: i128) -> Self {
        Self { num: value, den: 1 }
    }

    fn is_zero(&self) -> bool {
        self.num == 0
    }

    fn is_integer(&self) -> bool {
        self.den == 1 || self.num % self.den == 0
    }

    fn to_int(&self) -> i128 {
        self.num / self.den
    }
}

impl std::ops::Add for Frac {
    type Output = Self;
    fn add(self, rhs: Self) -> Self {
        Frac::new(self.num * rhs.den + rhs.num * self.den, self.den * rhs.den)
    }
}

impl std::ops::Sub for Frac {
    type Output = Self;
    fn sub(self, rhs: Self) -> Self {
        Frac::new(self.num * rhs.den - rhs.num * self.den, self.den * rhs.den)
    }
}

impl std::ops::Mul for Frac {
    type Output = Self;
    fn mul(self, rhs: Self) -> Self {
        Frac::new(self.num * rhs.num, self.den * rhs.den)
    }
}

impl std::ops::Div for Frac {
    type Output = Self;
    fn div(self, rhs: Self) -> Self {
        Frac::new(self.num * rhs.den, self.den * rhs.num)
    }
}

fn gcd(mut a: i128, mut b: i128) -> i128 {
    while b != 0 {
        let t = a % b;
        a = b;
        b = t;
    }
    a.abs()
}

fn parse_line(line: &str) -> (String, Vec<Vec<usize>>, Vec<i64>) {
    let line = line.trim();
    let l_bracket = line.find('[').unwrap();
    let r_bracket = line.find(']').unwrap();
    let lights = line[l_bracket + 1..r_bracket].to_string();

    let l_brace = line.find('{').unwrap();
    let r_brace = line.find('}').unwrap();
    let jolts: Vec<i64> = line[l_brace + 1..r_brace]
        .split(',')
        .filter(|s| !s.trim().is_empty())
        .map(|s| s.trim().parse().unwrap())
        .collect();

    let mut buttons: Vec<Vec<usize>> = Vec::new();
    let mut idx = r_bracket + 1;
    while idx < l_brace {
        if let Some(pos) = line[idx..l_brace].find('(') {
            let start = idx + pos;
            let end = line[start..l_brace].find(')').unwrap() + start;
            let content = &line[start + 1..end];
            let indices = if content.trim().is_empty() {
                Vec::new()
            } else {
                content
                    .split(',')
                    .map(|s| s.trim().parse::<usize>().unwrap())
                    .collect()
            };
            buttons.push(indices);
            idx = end + 1;
        } else {
            break;
        }
    }

    (lights, buttons, jolts)
}

fn min_presses_lights(lights: &str, buttons: &[Vec<usize>]) -> u64 {
    let mut target: u32 = 0;
    for (i, ch) in lights.chars().enumerate() {
        if ch == '#' {
            target |= 1 << i;
        }
    }
    let masks: Vec<u32> = buttons
        .iter()
        .map(|btn| btn.iter().fold(0u32, |acc, &i| acc | (1 << i)))
        .collect();

    let mut best = u64::MAX;
    let n = masks.len();
    for subset in 0u32..(1u32 << n) {
        let mut value: u32 = 0;
        let mut count = 0u64;
        for i in 0..n {
            if (subset >> i) & 1 == 1 {
                value ^= masks[i];
                count += 1;
            }
        }
        if value == target && count < best {
            best = count;
        }
    }
    best
}

fn min_presses_jolts(buttons: &[Vec<usize>], targets: &[i64]) -> i128 {
    let m = targets.len();
    let n = buttons.len();

    let mut matrix: Vec<Vec<Frac>> = vec![vec![Frac::from_int(0); n]; m];
    for (j, btn) in buttons.iter().enumerate() {
        for &idx in btn {
            matrix[idx][j] = Frac::from_int(1);
        }
    }
    let mut b: Vec<Frac> = targets.iter().map(|&v| Frac::from_int(v as i128)).collect();

    let mut pivot_cols: Vec<Option<usize>> = vec![None; m];
    let mut row = 0usize;
    for col in 0..n {
        if row >= m {
            break;
        }
        let mut pivot = None;
        for r in row..m {
            if !matrix[r][col].is_zero() {
                pivot = Some(r);
                break;
            }
        }
        let pivot = match pivot {
            Some(p) => p,
            None => continue,
        };
        if pivot != row {
            matrix.swap(pivot, row);
            b.swap(pivot, row);
        }
        let pivot_val = matrix[row][col];
        for c in col..n {
            matrix[row][c] = matrix[row][c] / pivot_val;
        }
        b[row] = b[row] / pivot_val;
        for r in 0..m {
            if r == row || matrix[r][col].is_zero() {
                continue;
            }
            let factor = matrix[r][col];
            for c in col..n {
                matrix[r][c] = matrix[r][c] - factor * matrix[row][c];
            }
            b[r] = b[r] - factor * b[row];
        }
        pivot_cols[row] = Some(col);
        row += 1;
    }

    for r in 0..m {
        let all_zero = matrix[r].iter().all(|v| v.is_zero());
        if all_zero && !b[r].is_zero() {
            return 0;
        }
    }

    let mut is_pivot = vec![false; n];
    for &p in &pivot_cols {
        if let Some(col) = p {
            is_pivot[col] = true;
        }
    }
    let free_cols: Vec<usize> = (0..n).filter(|&c| !is_pivot[c]).collect();

    let mut pivot_exprs: Vec<(usize, Frac, Vec<(usize, Frac)>)> = Vec::new();
    for (r, &pcol) in pivot_cols.iter().enumerate() {
        if let Some(pc) = pcol {
            let mut coeffs = Vec::new();
            for (fi, &fc) in free_cols.iter().enumerate() {
                if !matrix[r][fc].is_zero() {
                    coeffs.push((fi, matrix[r][fc]));
                }
            }
            pivot_exprs.push((pc, b[r], coeffs));
        }
    }

    let mut bounds: Vec<i128> = vec![0; n];
    let sum_targets: i128 = targets.iter().map(|&v| v as i128).sum();
    for (i, btn) in buttons.iter().enumerate() {
        if btn.is_empty() {
            bounds[i] = 0;
            continue;
        }
        let mut maxv = i128::MAX;
        for &idx in btn {
            maxv = maxv.min(targets[idx] as i128);
        }
        bounds[i] = maxv.min(sum_targets);
    }

    let mut best = sum_targets;
    let mut free_vals: Vec<i128> = vec![0; free_cols.len()];

    fn search(
        idx: usize,
        free_cols: &[usize],
        bounds: &[i128],
        free_vals: &mut [i128],
        pivot_exprs: &[(usize, Frac, Vec<(usize, Frac)>)],
        best: &mut i128,
        sum_so_far: i128,
    ) {
        if idx == free_cols.len() {
            let mut total = sum_so_far;
            for (_pc, base, coeffs) in pivot_exprs {
                let mut value = *base;
                for (fi, coeff) in coeffs {
                    let v = free_vals[*fi];
                    value = value - *coeff * Frac::from_int(v);
                }
                if !value.is_integer() {
                    return;
                }
                let val = value.to_int();
                if val < 0 {
                    return;
                }
                total += val;
                if total >= *best {
                    return;
                }
            }
            *best = total;
            return;
        }

        let col = free_cols[idx];
        let bound = bounds[col];
        for v in 0..=bound {
            let new_sum = sum_so_far + v;
            if new_sum >= *best {
                break;
            }
            free_vals[idx] = v;
            search(idx + 1, free_cols, bounds, free_vals, pivot_exprs, best, new_sum);
        }
    }

    search(
        0,
        &free_cols,
        &bounds,
        &mut free_vals,
        &pivot_exprs,
        &mut best,
        0,
    );

    best
}

pub fn solve_part1(input: &str) -> u64 {
    input
        .lines()
        .filter(|l| !l.trim().is_empty())
        .map(|line| {
            let (lights, buttons, _jolts) = parse_line(line);
            min_presses_lights(&lights, &buttons)
        })
        .sum()
}

pub fn solve_part2(input: &str) -> i128 {
    input
        .lines()
        .filter(|l| !l.trim().is_empty())
        .map(|line| {
            let (_lights, buttons, jolts) = parse_line(line);
            min_presses_jolts(&buttons, &jolts)
        })
        .sum()
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}\n[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}\n[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 7);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 33);
    }
}
