function parseInput(input) {
  const lines = input.split('\n').map((line) => line.trim());
  const shapes = [];

  let i = 0;
  while (i < lines.length) {
    const line = lines[i];
    if (!line) {
      i += 1;
      continue;
    }
    if (line.includes('x')) {
      break;
    }
    if (line.endsWith(':')) {
      i += 1;
      const cells = [];
      for (let y = 0; y < 3 && i < lines.length; y += 1, i += 1) {
        for (let x = 0; x < lines[i].length; x += 1) {
          if (lines[i][x] === '#') {
            cells.push([x, y]);
          }
        }
      }
      shapes.push({ cells, area: cells.length });
    } else {
      i += 1;
    }
  }

  const regions = [];
  for (; i < lines.length; i += 1) {
    const line = lines[i];
    if (!line) {
      continue;
    }
    const [size, countsRaw = ''] = line.split(':');
    const [wRaw, hRaw] = size.split('x');
    const w = Number.parseInt(wRaw, 10);
    const h = Number.parseInt(hRaw, 10);
    const counts = countsRaw
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .map((v) => Number.parseInt(v, 10));
    regions.push([w, h, counts]);
  }

  return { shapes, regions };
}

function rotateCells(cells) {
  return cells.map(([x, y]) => [2 - y, x]);
}

function flipCells(cells) {
  return cells.map(([x, y]) => [2 - x, y]);
}

function normalize(cells) {
  let minX = Infinity;
  let minY = Infinity;
  for (const [x, y] of cells) {
    if (x < minX) minX = x;
    if (y < minY) minY = y;
  }
  const out = cells.map(([x, y]) => [x - minX, y - minY]);
  out.sort((a, b) => (a[0] - b[0]) || (a[1] - b[1]));
  return out;
}

function keyForCells(cells) {
  return cells.map(([x, y]) => `${x},${y}`).join(';');
}

function variants(shape) {
  const seen = new Map();
  let current = shape.cells.map(([x, y]) => [x, y]);
  for (let r = 0; r < 4; r += 1) {
    const norm = normalize(current);
    seen.set(keyForCells(norm), norm);

    const flipped = normalize(flipCells(current));
    seen.set(keyForCells(flipped), flipped);

    current = rotateCells(current);
  }
  return [...seen.values()];
}

function canFitExact(w, h, shapes, counts) {
  const area = w * h;
  if (area > 64) {
    return false;
  }

  const pieces = [];
  for (let idx = 0; idx < counts.length; idx += 1) {
    for (let k = 0; k < counts[idx]; k += 1) {
      pieces.push(idx);
    }
  }

  if (pieces.length === 0) {
    return true;
  }
  if (pieces.length > 12) {
    return false;
  }

  const placements = [];
  for (const shape of shapes) {
    const masks = new Map();
    for (const variant of variants(shape)) {
      let maxX = 0;
      let maxY = 0;
      for (const [x, y] of variant) {
        if (x > maxX) maxX = x;
        if (y > maxY) maxY = y;
      }
      if (maxX + 1 > w || maxY + 1 > h) {
        continue;
      }

      for (let y = 0; y <= h - maxY - 1; y += 1) {
        for (let x = 0; x <= w - maxX - 1; x += 1) {
          let mask = 0n;
          for (const [dx, dy] of variant) {
            const cx = x + dx;
            const cy = y + dy;
            const bit = cy * w + cx;
            mask |= 1n << BigInt(bit);
          }
          masks.set(mask.toString(), mask);
        }
      }
    }
    placements.push([...masks.values()]);
  }

  pieces.sort((a, b) => placements[a].length - placements[b].length);
  const memo = new Map();

  function dfs(idx, occupied) {
    if (idx === pieces.length) {
      return true;
    }

    const key = `${idx}|${occupied.toString()}`;
    if (memo.has(key)) {
      return memo.get(key);
    }

    const shapeIdx = pieces[idx];
    for (const mask of placements[shapeIdx]) {
      if ((occupied & mask) === 0n) {
        if (dfs(idx + 1, occupied | mask)) {
          memo.set(key, true);
          return true;
        }
      }
    }

    memo.set(key, false);
    return false;
  }

  return dfs(0, 0n);
}

function solvePart1(input) {
  const { shapes, regions } = parseInput(input);
  let count = 0;

  for (const [w, h, counts] of regions) {
    let totalArea = 0;
    for (let i = 0; i < counts.length; i += 1) {
      totalArea += counts[i] * shapes[i].area;
    }

    const fits =
      w * h <= 64 && counts.reduce((a, b) => a + b, 0) <= 12
        ? canFitExact(w, h, shapes, counts)
        : totalArea <= w * h;

    if (fits) {
      count += 1;
    }
  }

  return count;
}

module.exports = {
  solvePart1,
};
