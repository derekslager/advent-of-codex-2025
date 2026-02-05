function parseInput(input) {
  const ranges = [];
  const ids = [];
  let inRanges = true;

  for (const rawLine of input.split('\n')) {
    const line = rawLine.trim();
    if (!line) {
      inRanges = false;
      continue;
    }
    if (inRanges) {
      const [aRaw, bRaw] = line.split('-');
      const a = Number.parseInt(aRaw, 10);
      const b = Number.parseInt(bRaw, 10);
      ranges.push(a <= b ? [a, b] : [b, a]);
    } else {
      ids.push(Number.parseInt(line, 10));
    }
  }

  return { ranges, ids };
}

function mergeRanges(ranges) {
  if (ranges.length === 0) {
    return [];
  }

  const sorted = [...ranges].sort((a, b) => a[0] - b[0]);
  const merged = [];
  let current = [...sorted[0]];

  for (let i = 1; i < sorted.length; i += 1) {
    const [start, end] = sorted[i];
    if (start <= current[1] + 1) {
      if (end > current[1]) {
        current[1] = end;
      }
    } else {
      merged.push(current);
      current = [start, end];
    }
  }

  merged.push(current);
  return merged;
}

function isFresh(merged, id) {
  let lo = 0;
  let hi = merged.length;
  while (lo < hi) {
    const mid = (lo + hi) >> 1;
    const [start, end] = merged[mid];
    if (id < start) {
      hi = mid;
    } else if (id > end) {
      lo = mid + 1;
    } else {
      return true;
    }
  }
  return false;
}

function solvePart1(input) {
  const { ranges, ids } = parseInput(input);
  const merged = mergeRanges(ranges);
  let count = 0;
  for (const id of ids) {
    if (isFresh(merged, id)) {
      count += 1;
    }
  }
  return count;
}

function solvePart2(input) {
  const { ranges } = parseInput(input);
  const merged = mergeRanges(ranges);
  let total = 0n;
  for (const [start, end] of merged) {
    total += BigInt(end - start + 1);
  }
  return total;
}

module.exports = {
  solvePart1,
  solvePart2,
};
