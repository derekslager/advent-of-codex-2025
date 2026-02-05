function toGrid(input) {
  const lines = input.split('\n').filter((line) => line.trim().length > 0);
  let width = 0;
  for (const line of lines) {
    if (line.length > width) {
      width = line.length;
    }
  }

  return lines.map((line) => {
    const row = [...line];
    while (row.length < width) {
      row.push(' ');
    }
    return row;
  });
}

function segments(grid) {
  const rows = grid.length;
  if (rows === 0) {
    return [];
  }
  const cols = grid[0].length;
  const result = [];
  let c = 0;

  while (c < cols) {
    let allSpace = true;
    for (let r = 0; r < rows; r += 1) {
      if (grid[r][c] !== ' ') {
        allSpace = false;
        break;
      }
    }
    if (allSpace) {
      c += 1;
      continue;
    }

    const start = c;
    while (c < cols) {
      let colSpace = true;
      for (let r = 0; r < rows; r += 1) {
        if (grid[r][c] !== ' ') {
          colSpace = false;
          break;
        }
      }
      if (colSpace) {
        break;
      }
      c += 1;
    }
    result.push([start, c - 1]);
  }

  return result;
}

function opForSegment(grid, start, end) {
  const opRow = grid.length - 1;
  for (let c = start; c <= end; c += 1) {
    const ch = grid[opRow][c];
    if (ch !== ' ') {
      return ch;
    }
  }
  throw new Error('missing operator');
}

function valuePart1(grid, start, end) {
  const op = opForSegment(grid, start, end);
  const nums = [];

  for (let r = 0; r < grid.length - 1; r += 1) {
    let num = 0n;
    let hasDigit = false;
    for (let c = start; c <= end; c += 1) {
      const ch = grid[r][c];
      if (ch >= '0' && ch <= '9') {
        num = num * 10n + BigInt(ch.charCodeAt(0) - 48);
        hasDigit = true;
      }
    }
    if (hasDigit) {
      nums.push(num);
    }
  }

  if (op === '+') {
    return nums.reduce((a, b) => a + b, 0n);
  }
  if (op === '*') {
    return nums.reduce((a, b) => a * b, 1n);
  }
  throw new Error(`invalid operator: ${op}`);
}

function valuePart2(grid, start, end) {
  const op = opForSegment(grid, start, end);
  const nums = [];

  for (let c = end; c >= start; c -= 1) {
    let num = 0n;
    let hasDigit = false;
    for (let r = 0; r < grid.length - 1; r += 1) {
      const ch = grid[r][c];
      if (ch >= '0' && ch <= '9') {
        num = num * 10n + BigInt(ch.charCodeAt(0) - 48);
        hasDigit = true;
      }
    }
    if (hasDigit) {
      nums.push(num);
    }
  }

  if (op === '+') {
    return nums.reduce((a, b) => a + b, 0n);
  }
  if (op === '*') {
    return nums.reduce((a, b) => a * b, 1n);
  }
  throw new Error(`invalid operator: ${op}`);
}

function solvePart1(input) {
  const grid = toGrid(input);
  let total = 0n;
  for (const [start, end] of segments(grid)) {
    total += valuePart1(grid, start, end);
  }
  return total;
}

function solvePart2(input) {
  const grid = toGrid(input);
  let total = 0n;
  for (const [start, end] of segments(grid)) {
    total += valuePart2(grid, start, end);
  }
  return total;
}

module.exports = {
  solvePart1,
  solvePart2,
};
