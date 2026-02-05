function parseRanges(input) {
  return input
    .split(/[,\s]+/)
    .map((s) => s.trim())
    .filter(Boolean)
    .map((item) => {
      const [aRaw, bRaw] = item.split('-');
      const a = Number.parseInt(aRaw, 10);
      const b = Number.parseInt(bRaw, 10);
      return a <= b ? [a, b] : [b, a];
    });
}

function maxDigits(ranges) {
  let maxValue = 0;
  for (const [a, b] of ranges) {
    if (a > maxValue) maxValue = a;
    if (b > maxValue) maxValue = b;
  }
  return String(maxValue).length;
}

function buildRepeatedNumbers(maxDigitsValue, exactReps = null) {
  const pow10 = [1];
  for (let i = 1; i <= maxDigitsValue; i += 1) {
    pow10.push(pow10[i - 1] * 10);
  }

  const values = new Set();
  for (let d = 1; d <= maxDigitsValue; d += 1) {
    const tMin = 2;
    const tMax = Math.floor(maxDigitsValue / d);
    if (tMax < tMin) {
      continue;
    }

    const reps = [];
    if (exactReps === null) {
      for (let t = tMin; t <= tMax; t += 1) {
        reps.push(t);
      }
    } else if (exactReps >= tMin && exactReps <= tMax) {
      reps.push(exactReps);
    }

    if (reps.length === 0) {
      continue;
    }

    const start = pow10[d - 1];
    const end = pow10[d] - 1;
    const block = pow10[d];
    for (let p = start; p <= end; p += 1) {
      for (const t of reps) {
        let n = 0;
        for (let i = 0; i < t; i += 1) {
          n = n * block + p;
        }
        values.add(n);
      }
    }
  }

  return [...values].sort((a, b) => a - b);
}

function lowerBound(values, target) {
  let lo = 0;
  let hi = values.length;
  while (lo < hi) {
    const mid = (lo + hi) >> 1;
    if (values[mid] < target) {
      lo = mid + 1;
    } else {
      hi = mid;
    }
  }
  return lo;
}

function upperBound(values, target) {
  let lo = 0;
  let hi = values.length;
  while (lo < hi) {
    const mid = (lo + hi) >> 1;
    if (values[mid] <= target) {
      lo = mid + 1;
    } else {
      hi = mid;
    }
  }
  return lo;
}

function sumForRanges(values, ranges) {
  const prefix = [0n];
  for (const v of values) {
    prefix.push(prefix[prefix.length - 1] + BigInt(v));
  }

  let total = 0n;
  for (const [l, r] of ranges) {
    const lo = lowerBound(values, l);
    const hi = upperBound(values, r);
    total += prefix[hi] - prefix[lo];
  }
  return total;
}

function solvePart1(input) {
  const ranges = parseRanges(input);
  const digits = maxDigits(ranges);
  const values = buildRepeatedNumbers(digits, 2);
  return sumForRanges(values, ranges);
}

function solvePart2(input) {
  const ranges = parseRanges(input);
  const digits = maxDigits(ranges);
  const values = buildRepeatedNumbers(digits, null);
  return sumForRanges(values, ranges);
}

module.exports = {
  solvePart1,
  solvePart2,
};
