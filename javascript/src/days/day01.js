function parse(input) {
  return input
    .trim()
    .split(/\n+/)
    .filter(Boolean)
    .map((line) => {
      const dir = line[0];
      const dist = Number.parseInt(line.slice(1), 10);
      return [dir, dist];
    });
}

function mod(n, m) {
  return ((n % m) + m) % m;
}

function solvePart1(input) {
  let pos = 50;
  let hits = 0;
  for (const [dir, dist] of parse(input)) {
    pos = mod(pos + (dir === 'L' ? -dist : dist), 100);
    if (pos === 0) {
      hits += 1;
    }
  }
  return hits;
}

function solvePart2(input) {
  let pos = 50;
  let hits = 0;
  for (const [dir, dist] of parse(input)) {
    const k = dir === 'L' ? mod(pos, 100) : mod(100 - pos, 100);
    const first = k === 0 ? 100 : k;
    if (dist >= first) {
      hits += 1 + Math.floor((dist - first) / 100);
    }
    pos = mod(pos + (dir === 'L' ? -dist : dist), 100);
  }
  return hits;
}

module.exports = {
  solvePart1,
  solvePart2,
};
