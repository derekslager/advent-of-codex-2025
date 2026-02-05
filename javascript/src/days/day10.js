class Frac {
  constructor(num, den) {
    if (den === 0n) {
      throw new Error('division by zero');
    }
    if (num === 0n) {
      this.num = 0n;
      this.den = 1n;
      return;
    }

    let n = num;
    let d = den;
    if (d < 0n) {
      n = -n;
      d = -d;
    }
    const g = gcd(absBigInt(n), d);
    this.num = n / g;
    this.den = d / g;
  }

  static fromInt(value) {
    return new Frac(value, 1n);
  }

  isZero() {
    return this.num === 0n;
  }

  isInteger() {
    return this.den === 1n || this.num % this.den === 0n;
  }

  toInt() {
    return this.num / this.den;
  }

  add(rhs) {
    return new Frac(this.num * rhs.den + rhs.num * this.den, this.den * rhs.den);
  }

  sub(rhs) {
    return new Frac(this.num * rhs.den - rhs.num * this.den, this.den * rhs.den);
  }

  mul(rhs) {
    return new Frac(this.num * rhs.num, this.den * rhs.den);
  }

  div(rhs) {
    return new Frac(this.num * rhs.den, this.den * rhs.num);
  }
}

function absBigInt(v) {
  return v < 0n ? -v : v;
}

function gcd(a, b) {
  let x = a;
  let y = b;
  while (y !== 0n) {
    const t = x % y;
    x = y;
    y = t;
  }
  return absBigInt(x);
}

function parseLine(line) {
  const trimmed = line.trim();
  const lBracket = trimmed.indexOf('[');
  const rBracket = trimmed.indexOf(']');
  const lights = trimmed.slice(lBracket + 1, rBracket);

  const lBrace = trimmed.indexOf('{');
  const rBrace = trimmed.indexOf('}');
  const jolts = trimmed
    .slice(lBrace + 1, rBrace)
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
    .map((s) => Number.parseInt(s, 10));

  const buttons = [];
  let idx = rBracket + 1;
  while (idx < lBrace) {
    const nextOpen = trimmed.slice(idx, lBrace).indexOf('(');
    if (nextOpen === -1) {
      break;
    }
    const start = idx + nextOpen;
    const end = trimmed.indexOf(')', start);
    const content = trimmed.slice(start + 1, end);
    const indices = content.trim()
      ? content.split(',').map((s) => Number.parseInt(s.trim(), 10))
      : [];
    buttons.push(indices);
    idx = end + 1;
  }

  return { lights, buttons, jolts };
}

function minPressesLights(lights, buttons) {
  let target = 0n;
  for (let i = 0; i < lights.length; i += 1) {
    if (lights[i] === '#') {
      target |= 1n << BigInt(i);
    }
  }

  const masks = buttons.map((btn) => {
    let mask = 0n;
    for (const i of btn) {
      mask |= 1n << BigInt(i);
    }
    return mask;
  });

  const n = masks.length;
  const maxSubset = 1n << BigInt(n);
  let best = Number.MAX_SAFE_INTEGER;

  for (let subset = 0n; subset < maxSubset; subset += 1n) {
    let value = 0n;
    let count = 0;
    for (let i = 0; i < n; i += 1) {
      if (((subset >> BigInt(i)) & 1n) === 1n) {
        value ^= masks[i];
        count += 1;
      }
    }
    if (value === target && count < best) {
      best = count;
    }
  }

  return best;
}

function minPressesJolts(buttons, targets) {
  const m = targets.length;
  const n = buttons.length;

  const matrix = Array.from({ length: m }, () =>
    Array.from({ length: n }, () => Frac.fromInt(0n))
  );
  for (let j = 0; j < buttons.length; j += 1) {
    for (const idx of buttons[j]) {
      matrix[idx][j] = Frac.fromInt(1n);
    }
  }
  const b = targets.map((v) => Frac.fromInt(BigInt(v)));

  const pivotCols = Array(m).fill(null);
  let row = 0;

  for (let col = 0; col < n && row < m; col += 1) {
    let pivot = null;
    for (let r = row; r < m; r += 1) {
      if (!matrix[r][col].isZero()) {
        pivot = r;
        break;
      }
    }
    if (pivot === null) {
      continue;
    }

    if (pivot !== row) {
      [matrix[pivot], matrix[row]] = [matrix[row], matrix[pivot]];
      [b[pivot], b[row]] = [b[row], b[pivot]];
    }

    const pivotVal = matrix[row][col];
    for (let c = col; c < n; c += 1) {
      matrix[row][c] = matrix[row][c].div(pivotVal);
    }
    b[row] = b[row].div(pivotVal);

    for (let r = 0; r < m; r += 1) {
      if (r === row || matrix[r][col].isZero()) {
        continue;
      }
      const factor = matrix[r][col];
      for (let c = col; c < n; c += 1) {
        matrix[r][c] = matrix[r][c].sub(factor.mul(matrix[row][c]));
      }
      b[r] = b[r].sub(factor.mul(b[row]));
    }

    pivotCols[row] = col;
    row += 1;
  }

  for (let r = 0; r < m; r += 1) {
    const allZero = matrix[r].every((v) => v.isZero());
    if (allZero && !b[r].isZero()) {
      return 0n;
    }
  }

  const isPivot = Array(n).fill(false);
  for (const pcol of pivotCols) {
    if (pcol !== null) {
      isPivot[pcol] = true;
    }
  }

  const freeCols = [];
  for (let c = 0; c < n; c += 1) {
    if (!isPivot[c]) {
      freeCols.push(c);
    }
  }

  const pivotExprs = [];
  for (let r = 0; r < pivotCols.length; r += 1) {
    const pc = pivotCols[r];
    if (pc === null) {
      continue;
    }
    const coeffs = [];
    for (let fi = 0; fi < freeCols.length; fi += 1) {
      const fc = freeCols[fi];
      if (!matrix[r][fc].isZero()) {
        coeffs.push([fi, matrix[r][fc]]);
      }
    }
    pivotExprs.push([pc, b[r], coeffs]);
  }

  const sumTargets = targets.reduce((acc, v) => acc + BigInt(v), 0n);
  const bounds = Array(n).fill(0n);
  for (let i = 0; i < buttons.length; i += 1) {
    const btn = buttons[i];
    if (btn.length === 0) {
      bounds[i] = 0n;
      continue;
    }

    let maxv = null;
    for (const idx of btn) {
      const t = BigInt(targets[idx]);
      if (maxv === null || t < maxv) {
        maxv = t;
      }
    }
    bounds[i] = maxv < sumTargets ? maxv : sumTargets;
  }

  let best = sumTargets;
  const freeVals = Array(freeCols.length).fill(0n);

  function search(idx, sumSoFar) {
    if (idx === freeCols.length) {
      let total = sumSoFar;
      for (const [, base, coeffs] of pivotExprs) {
        let value = base;
        for (const [fi, coeff] of coeffs) {
          value = value.sub(coeff.mul(Frac.fromInt(freeVals[fi])));
        }
        if (!value.isInteger()) {
          return;
        }
        const val = value.toInt();
        if (val < 0n) {
          return;
        }
        total += val;
        if (total >= best) {
          return;
        }
      }
      best = total;
      return;
    }

    const col = freeCols[idx];
    const bound = bounds[col];
    for (let v = 0n; v <= bound; v += 1n) {
      const newSum = sumSoFar + v;
      if (newSum >= best) {
        break;
      }
      freeVals[idx] = v;
      search(idx + 1, newSum);
    }
  }

  search(0, 0n);
  return best;
}

function solvePart1(input) {
  let total = 0;
  for (const rawLine of input.split('\n')) {
    if (!rawLine.trim()) {
      continue;
    }
    const { lights, buttons } = parseLine(rawLine);
    total += minPressesLights(lights, buttons);
  }
  return total;
}

function solvePart2(input) {
  let total = 0n;
  for (const rawLine of input.split('\n')) {
    if (!rawLine.trim()) {
      continue;
    }
    const { buttons, jolts } = parseLine(rawLine);
    total += minPressesJolts(buttons, jolts);
  }
  return total;
}

module.exports = {
  solvePart1,
  solvePart2,
};
