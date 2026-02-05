#[derive(Clone, Copy)]
struct Point {
    x: i64,
    y: i64,
}

#[derive(Clone, Copy)]
struct Edge {
    x1: i64,
    y1: i64,
    x2: i64,
    y2: i64,
    vertical: bool,
}

fn parse_points(input: &str) -> Vec<Point> {
    input
        .lines()
        .filter(|l| !l.trim().is_empty())
        .map(|line| {
            let mut it = line.trim().split(',');
            let x: i64 = it.next().unwrap().parse().unwrap();
            let y: i64 = it.next().unwrap().parse().unwrap();
            Point { x, y }
        })
        .collect()
}

fn build_edges(points: &[Point]) -> Vec<Edge> {
    let mut edges = Vec::new();
    for i in 0..points.len() {
        let a = points[i];
        let b = points[(i + 1) % points.len()];
        if a.x == b.x {
            edges.push(Edge {
                x1: a.x,
                y1: a.y,
                x2: b.x,
                y2: b.y,
                vertical: true,
            });
        } else {
            edges.push(Edge {
                x1: a.x,
                y1: a.y,
                x2: b.x,
                y2: b.y,
                vertical: false,
            });
        }
    }
    edges
}

fn point_on_edge(p: Point, e: Edge) -> bool {
    if e.vertical {
        if p.x != e.x1 {
            return false;
        }
        let (y1, y2) = if e.y1 <= e.y2 { (e.y1, e.y2) } else { (e.y2, e.y1) };
        p.y >= y1 && p.y <= y2
    } else {
        if p.y != e.y1 {
            return false;
        }
        let (x1, x2) = if e.x1 <= e.x2 { (e.x1, e.x2) } else { (e.x2, e.x1) };
        p.x >= x1 && p.x <= x2
    }
}

fn point_in_polygon(p: Point, edges: &[Edge]) -> bool {
    for &e in edges {
        if point_on_edge(p, e) {
            return true;
        }
    }

    let mut crossings = 0u32;
    for &e in edges {
        if !e.vertical {
            continue;
        }
        let x = e.x1;
        let (y1, y2) = if e.y1 <= e.y2 { (e.y1, e.y2) } else { (e.y2, e.y1) };
        if p.y >= y1 && p.y < y2 && p.x < x {
            crossings += 1;
        }
    }
    crossings % 2 == 1
}

fn rect_contains_only_polygon(rect: (i64, i64, i64, i64), edges: &[Edge]) -> bool {
    let (x1, x2, y1, y2) = rect;
    for &e in edges {
        if e.vertical {
            let x = e.x1;
            if x1 < x && x < x2 {
                let (ey1, ey2) = if e.y1 <= e.y2 { (e.y1, e.y2) } else { (e.y2, e.y1) };
                let overlap = ey1 < y2 && ey2 > y1;
                if overlap {
                    return false;
                }
            }
        } else {
            let y = e.y1;
            if y1 < y && y < y2 {
                let (ex1, ex2) = if e.x1 <= e.x2 { (e.x1, e.x2) } else { (e.x2, e.x1) };
                let overlap = ex1 < x2 && ex2 > x1;
                if overlap {
                    return false;
                }
            }
        }
    }
    true
}

pub fn solve_part1(input: &str) -> i128 {
    let points = parse_points(input);
    let mut best = 0i128;
    for i in 0..points.len() {
        for j in (i + 1)..points.len() {
            let dx = (points[i].x - points[j].x).abs() as i128 + 1;
            let dy = (points[i].y - points[j].y).abs() as i128 + 1;
            let area = dx * dy;
            if area > best {
                best = area;
            }
        }
    }
    best
}

pub fn solve_part2(input: &str) -> i128 {
    let points = parse_points(input);
    let edges = build_edges(&points);
    let mut best = 0i128;
    for i in 0..points.len() {
        for j in (i + 1)..points.len() {
            let x1 = points[i].x.min(points[j].x);
            let x2 = points[i].x.max(points[j].x);
            let y1 = points[i].y.min(points[j].y);
            let y2 = points[i].y.max(points[j].y);
            let area = (x2 - x1 + 1) as i128 * (y2 - y1 + 1) as i128;
            if area <= best {
                continue;
            }
            let corners = [
                Point { x: x1, y: y1 },
                Point { x: x1, y: y2 },
                Point { x: x2, y: y1 },
                Point { x: x2, y: y2 },
            ];
            if !corners.iter().all(|&p| point_in_polygon(p, &edges)) {
                continue;
            }
            if rect_contains_only_polygon((x1, x2, y1, y2), &edges) {
                best = area;
            }
        }
    }
    best
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE: &str = "7,1\n11,1\n11,7\n9,7\n9,5\n2,5\n2,3\n7,3\n";

    #[test]
    fn part1_sample() {
        assert_eq!(solve_part1(SAMPLE), 50);
    }

    #[test]
    fn part2_sample() {
        assert_eq!(solve_part2(SAMPLE), 24);
    }
}
