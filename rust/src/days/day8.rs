#[derive(Clone)]
struct Dsu {
    parent: Vec<usize>,
    size: Vec<usize>,
    components: usize,
}

impl Dsu {
    fn new(n: usize) -> Self {
        Self {
            parent: (0..n).collect(),
            size: vec![1; n],
            components: n,
        }
    }

    fn find(&mut self, x: usize) -> usize {
        if self.parent[x] != x {
            self.parent[x] = self.find(self.parent[x]);
        }
        self.parent[x]
    }

    fn union(&mut self, a: usize, b: usize) -> bool {
        let mut ra = self.find(a);
        let mut rb = self.find(b);
        if ra == rb {
            return false;
        }
        if self.size[ra] < self.size[rb] {
            std::mem::swap(&mut ra, &mut rb);
        }
        self.parent[rb] = ra;
        self.size[ra] += self.size[rb];
        self.components -= 1;
        true
    }
}

#[derive(Clone, Copy)]
struct Point {
    x: i64,
    y: i64,
    z: i64,
}

#[derive(Clone, Copy)]
struct Edge {
    dist2: i128,
    a: usize,
    b: usize,
}

fn parse_points(input: &str) -> Vec<Point> {
    input
        .lines()
        .filter(|l| !l.trim().is_empty())
        .map(|line| {
            let mut it = line.trim().split(',');
            let x: i64 = it.next().unwrap().parse().unwrap();
            let y: i64 = it.next().unwrap().parse().unwrap();
            let z: i64 = it.next().unwrap().parse().unwrap();
            Point { x, y, z }
        })
        .collect()
}

fn build_edges(points: &[Point]) -> Vec<Edge> {
    let mut edges = Vec::new();
    for i in 0..points.len() {
        for j in (i + 1)..points.len() {
            let dx = points[i].x - points[j].x;
            let dy = points[i].y - points[j].y;
            let dz = points[i].z - points[j].z;
            let dist2 = dx as i128 * dx as i128 + dy as i128 * dy as i128 + dz as i128 * dz as i128;
            edges.push(Edge { dist2, a: i, b: j });
        }
    }
    edges.sort_by(|e1, e2| e1.dist2.cmp(&e2.dist2).then_with(|| e1.a.cmp(&e2.a)).then_with(|| e1.b.cmp(&e2.b)));
    edges
}

fn solve_part1_with_limit(input: &str, limit: usize) -> u64 {
    let points = parse_points(input);
    let edges = build_edges(&points);
    let mut dsu = Dsu::new(points.len());
    for edge in edges.into_iter().take(limit) {
        dsu.union(edge.a, edge.b);
    }

    let mut sizes = Vec::new();
    for i in 0..points.len() {
        if dsu.find(i) == i {
            sizes.push(dsu.size[i] as u64);
        }
    }
    sizes.sort_unstable_by(|a, b| b.cmp(a));
    sizes.iter().take(3).product()
}

pub fn solve_part1(input: &str) -> u64 {
    solve_part1_with_limit(input, 1000)
}

pub fn solve_part2(input: &str) -> i128 {
    let points = parse_points(input);
    let edges = build_edges(&points);
    let mut dsu = Dsu::new(points.len());
    for edge in edges {
        if dsu.union(edge.a, edge.b) {
            if dsu.components == 1 {
                let xa = points[edge.a].x as i128;
                let xb = points[edge.b].x as i128;
                return xa * xb;
            }
        }
    }
    0
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "162,817,812\n57,618,57\n906,360,560\n592,479,940\n352,342,300\n466,668,158\n542,29,236\n431,825,988\n739,650,466\n52,470,668\n216,146,977\n819,987,18\n117,168,530\n805,96,715\n346,949,466\n970,615,88\n941,993,340\n862,61,35\n984,92,344\n425,690,689\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1_with_limit(SAMPLE, 10), 40);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 25272);
    }
}
