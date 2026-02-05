function parseGrid(input) {
  return input
    .split(/\n+/)
    .filter((line) => line.trim().length > 0)
    .map((line) => [...line.trim()].map((ch) => ch === '@'));
}

function neighborCounts(grid) {
  const rows = grid.length;
  const cols = rows === 0 ? 0 : grid[0].length;
  const counts = Array.from({ length: rows }, () => Array(cols).fill(0));
  const deltas = [
    [-1, -1],
    [-1, 0],
    [-1, 1],
    [0, -1],
    [0, 1],
    [1, -1],
    [1, 0],
    [1, 1],
  ];

  for (let r = 0; r < rows; r += 1) {
    for (let c = 0; c < cols; c += 1) {
      if (!grid[r][c]) continue;
      let count = 0;
      for (const [dr, dc] of deltas) {
        const nr = r + dr;
        const nc = c + dc;
        if (nr >= 0 && nc >= 0 && nr < rows && nc < cols && grid[nr][nc]) {
          count += 1;
        }
      }
      counts[r][c] = count;
    }
  }
  return counts;
}

function solvePart1(input) {
  const grid = parseGrid(input);
  const counts = neighborCounts(grid);
  let accessible = 0;
  for (let r = 0; r < grid.length; r += 1) {
    for (let c = 0; c < grid[r].length; c += 1) {
      if (grid[r][c] && counts[r][c] < 4) {
        accessible += 1;
      }
    }
  }
  return accessible;
}

function solvePart2(input) {
  const grid = parseGrid(input);
  const rows = grid.length;
  const cols = rows === 0 ? 0 : grid[0].length;
  const counts = neighborCounts(grid);
  const deltas = [
    [-1, -1],
    [-1, 0],
    [-1, 1],
    [0, -1],
    [0, 1],
    [1, -1],
    [1, 0],
    [1, 1],
  ];

  const queue = [];
  let head = 0;
  for (let r = 0; r < rows; r += 1) {
    for (let c = 0; c < cols; c += 1) {
      if (grid[r][c] && counts[r][c] < 4) {
        queue.push([r, c]);
      }
    }
  }

  let removed = 0;
  while (head < queue.length) {
    const [r, c] = queue[head];
    head += 1;

    if (!grid[r][c] || counts[r][c] >= 4) {
      continue;
    }

    grid[r][c] = false;
    removed += 1;

    for (const [dr, dc] of deltas) {
      const nr = r + dr;
      const nc = c + dc;
      if (nr < 0 || nc < 0 || nr >= rows || nc >= cols) {
        continue;
      }
      if (!grid[nr][nc]) {
        continue;
      }
      counts[nr][nc] = Math.max(0, counts[nr][nc] - 1);
      if (counts[nr][nc] < 4) {
        queue.push([nr, nc]);
      }
    }
  }

  return removed;
}

module.exports = {
  solvePart1,
  solvePart2,
};
