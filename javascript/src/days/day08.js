class Dsu {
  constructor(n) {
    this.parent = Array.from({ length: n }, (_, i) => i);
    this.size = Array(n).fill(1);
    this.components = n;
  }

  find(x) {
    if (this.parent[x] !== x) {
      this.parent[x] = this.find(this.parent[x]);
    }
    return this.parent[x];
  }

  union(a, b) {
    let ra = this.find(a);
    let rb = this.find(b);
    if (ra === rb) {
      return false;
    }
    if (this.size[ra] < this.size[rb]) {
      [ra, rb] = [rb, ra];
    }
    this.parent[rb] = ra;
    this.size[ra] += this.size[rb];
    this.components -= 1;
    return true;
  }
}

function parsePoints(input) {
  return input
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => {
      const [x, y, z] = line.split(',').map((v) => Number.parseInt(v, 10));
      return { x, y, z };
    });
}

function buildEdges(points) {
  const edges = [];
  for (let i = 0; i < points.length; i += 1) {
    for (let j = i + 1; j < points.length; j += 1) {
      const dx = BigInt(points[i].x - points[j].x);
      const dy = BigInt(points[i].y - points[j].y);
      const dz = BigInt(points[i].z - points[j].z);
      const dist2 = dx * dx + dy * dy + dz * dz;
      edges.push({ dist2, a: i, b: j });
    }
  }
  edges.sort((e1, e2) => {
    if (e1.dist2 < e2.dist2) return -1;
    if (e1.dist2 > e2.dist2) return 1;
    if (e1.a !== e2.a) return e1.a - e2.a;
    return e1.b - e2.b;
  });
  return edges;
}

function solvePart1WithLimit(input, limit) {
  const points = parsePoints(input);
  const edges = buildEdges(points);
  const dsu = new Dsu(points.length);

  for (let i = 0; i < edges.length && i < limit; i += 1) {
    dsu.union(edges[i].a, edges[i].b);
  }

  const sizes = [];
  for (let i = 0; i < points.length; i += 1) {
    if (dsu.find(i) === i) {
      sizes.push(dsu.size[i]);
    }
  }

  sizes.sort((a, b) => b - a);
  let product = 1n;
  for (let i = 0; i < Math.min(3, sizes.length); i += 1) {
    product *= BigInt(sizes[i]);
  }
  return product;
}

function solvePart1(input) {
  return solvePart1WithLimit(input, 1000);
}

function solvePart2(input) {
  const points = parsePoints(input);
  const edges = buildEdges(points);
  const dsu = new Dsu(points.length);

  for (const edge of edges) {
    if (dsu.union(edge.a, edge.b) && dsu.components === 1) {
      return BigInt(points[edge.a].x) * BigInt(points[edge.b].x);
    }
  }
  return 0n;
}

module.exports = {
  solvePart1,
  solvePart2,
  solvePart1WithLimit,
};
