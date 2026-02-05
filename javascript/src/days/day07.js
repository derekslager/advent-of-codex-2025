function parseGrid(input) {
  const lines = input.split('\n').filter((line) => line.trim().length > 0);
  let width = 0;
  for (const line of lines) {
    if (line.length > width) {
      width = line.length;
    }
  }

  const grid = [];
  let sr = 0;
  let sc = 0;

  for (let r = 0; r < lines.length; r += 1) {
    const row = [...lines[r]];
    const sIndex = row.indexOf('S');
    if (sIndex !== -1) {
      sr = r;
      sc = sIndex;
    }
    while (row.length < width) {
      row.push(' ');
    }
    grid.push(row);
  }

  return { grid, sr, sc };
}

function solvePart1(input) {
  const { grid, sr, sc } = parseGrid(input);
  if (grid.length === 0) {
    return 0;
  }

  const rows = grid.length;
  const cols = grid[0].length;
  let splits = 0;
  let positions = new Set([sc]);

  for (let r = sr + 1; r < rows; r += 1) {
    if (positions.size === 0) {
      break;
    }
    const queue = [...positions];
    let head = 0;
    const seen = new Set();
    const nextPositions = new Set();

    while (head < queue.length) {
      const c = queue[head];
      head += 1;
      if (c < 0 || c >= cols || seen.has(c)) {
        continue;
      }
      seen.add(c);

      const cell = grid[r][c];
      if (cell === '^') {
        splits += 1;
        queue.push(c - 1, c + 1);
      } else {
        nextPositions.add(c);
      }
    }

    positions = nextPositions;
  }

  return splits;
}

function processRow(grid, row, countsIn, totalExitsRef) {
  const cols = grid[0].length;
  const pending = new Map(countsIn);
  const queue = [...pending.keys()];
  let head = 0;
  const next = new Map();

  while (head < queue.length) {
    const c = queue[head];
    head += 1;

    if (!pending.has(c)) {
      continue;
    }
    const count = pending.get(c);
    pending.delete(c);

    if (c < 0 || c >= cols) {
      continue;
    }

    const cell = grid[row][c];
    if (cell === '^') {
      for (const dest of [c - 1, c + 1]) {
        if (dest < 0 || dest >= cols) {
          totalExitsRef.total += count;
        } else {
          const prev = pending.get(dest) || 0n;
          pending.set(dest, prev + count);
          if (prev === 0n) {
            queue.push(dest);
          }
        }
      }
    } else {
      next.set(c, (next.get(c) || 0n) + count);
    }
  }

  return next;
}

function solvePart2(input) {
  const { grid, sr, sc } = parseGrid(input);
  if (grid.length === 0) {
    return 0n;
  }

  const rows = grid.length;
  let counts = new Map([[sc, 1n]]);
  const totalExitsRef = { total: 0n };

  for (let r = sr + 1; r < rows; r += 1) {
    if (counts.size === 0) {
      break;
    }
    counts = processRow(grid, r, counts, totalExitsRef);
  }

  for (const value of counts.values()) {
    totalExitsRef.total += value;
  }
  return totalExitsRef.total;
}

module.exports = {
  solvePart1,
  solvePart2,
};
