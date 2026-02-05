function parsePoints(input) {
  return input
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => {
      const [x, y] = line.split(',').map((v) => Number.parseInt(v, 10));
      return { x, y };
    });
}

function buildEdges(points) {
  const edges = [];
  for (let i = 0; i < points.length; i += 1) {
    const a = points[i];
    const b = points[(i + 1) % points.length];
    edges.push({
      x1: a.x,
      y1: a.y,
      x2: b.x,
      y2: b.y,
      vertical: a.x === b.x,
    });
  }
  return edges;
}

function pointOnEdge(p, e) {
  if (e.vertical) {
    if (p.x !== e.x1) {
      return false;
    }
    const y1 = Math.min(e.y1, e.y2);
    const y2 = Math.max(e.y1, e.y2);
    return p.y >= y1 && p.y <= y2;
  }

  if (p.y !== e.y1) {
    return false;
  }
  const x1 = Math.min(e.x1, e.x2);
  const x2 = Math.max(e.x1, e.x2);
  return p.x >= x1 && p.x <= x2;
}

function pointInPolygon(p, edges) {
  for (const edge of edges) {
    if (pointOnEdge(p, edge)) {
      return true;
    }
  }

  let crossings = 0;
  for (const edge of edges) {
    if (!edge.vertical) {
      continue;
    }
    const x = edge.x1;
    const y1 = Math.min(edge.y1, edge.y2);
    const y2 = Math.max(edge.y1, edge.y2);
    if (p.y >= y1 && p.y < y2 && p.x < x) {
      crossings += 1;
    }
  }

  return crossings % 2 === 1;
}

function rectContainsOnlyPolygon(rect, edges) {
  const [x1, x2, y1, y2] = rect;
  for (const edge of edges) {
    if (edge.vertical) {
      const x = edge.x1;
      if (x1 < x && x < x2) {
        const ey1 = Math.min(edge.y1, edge.y2);
        const ey2 = Math.max(edge.y1, edge.y2);
        const overlap = ey1 < y2 && ey2 > y1;
        if (overlap) {
          return false;
        }
      }
    } else {
      const y = edge.y1;
      if (y1 < y && y < y2) {
        const ex1 = Math.min(edge.x1, edge.x2);
        const ex2 = Math.max(edge.x1, edge.x2);
        const overlap = ex1 < x2 && ex2 > x1;
        if (overlap) {
          return false;
        }
      }
    }
  }
  return true;
}

function solvePart1(input) {
  const points = parsePoints(input);
  let best = 0n;

  for (let i = 0; i < points.length; i += 1) {
    for (let j = i + 1; j < points.length; j += 1) {
      const dx = BigInt(Math.abs(points[i].x - points[j].x) + 1);
      const dy = BigInt(Math.abs(points[i].y - points[j].y) + 1);
      const area = dx * dy;
      if (area > best) {
        best = area;
      }
    }
  }

  return best;
}

function solvePart2(input) {
  const points = parsePoints(input);
  const edges = buildEdges(points);
  let best = 0n;

  for (let i = 0; i < points.length; i += 1) {
    for (let j = i + 1; j < points.length; j += 1) {
      const x1 = Math.min(points[i].x, points[j].x);
      const x2 = Math.max(points[i].x, points[j].x);
      const y1 = Math.min(points[i].y, points[j].y);
      const y2 = Math.max(points[i].y, points[j].y);
      const area = BigInt(x2 - x1 + 1) * BigInt(y2 - y1 + 1);
      if (area <= best) {
        continue;
      }

      const corners = [
        { x: x1, y: y1 },
        { x: x1, y: y2 },
        { x: x2, y: y1 },
        { x: x2, y: y2 },
      ];
      if (!corners.every((p) => pointInPolygon(p, edges))) {
        continue;
      }
      if (rectContainsOnlyPolygon([x1, x2, y1, y2], edges)) {
        best = area;
      }
    }
  }

  return best;
}

module.exports = {
  solvePart1,
  solvePart2,
};
