function parseGraph(input) {
  const entries = [];
  const names = [];

  for (const rawLine of input.split('\n')) {
    const line = rawLine.trim();
    if (!line) {
      continue;
    }

    const [nameRaw, outputsRaw = ''] = line.split(':');
    const name = nameRaw.trim();
    const outputs = outputsRaw
      .split(/\s+/)
      .map((s) => s.trim())
      .filter(Boolean);

    entries.push([name, outputs]);
    names.push(name, ...outputs);
  }

  names.sort();
  const deduped = [];
  for (const name of names) {
    if (deduped.length === 0 || deduped[deduped.length - 1] !== name) {
      deduped.push(name);
    }
  }

  const index = new Map(deduped.map((name, i) => [name, i]));
  const adj = Array.from({ length: deduped.length }, () => []);

  for (const [name, outputs] of entries) {
    const from = index.get(name);
    for (const out of outputs) {
      adj[from].push(index.get(out));
    }
  }

  return { adj, index };
}

function countPaths(node, target, adj, memo) {
  if (node === target) {
    return 1n;
  }
  if (memo.has(node)) {
    return memo.get(node);
  }

  let total = 0n;
  for (const next of adj[node]) {
    total += countPaths(next, target, adj, memo);
  }
  memo.set(node, total);
  return total;
}

function countPathsWithFlags(node, target, adj, dac, fft, flags, memo) {
  let newFlags = flags;
  if (node === dac) {
    newFlags |= 1;
  }
  if (node === fft) {
    newFlags |= 2;
  }

  if (node === target) {
    return newFlags === 3 ? 1n : 0n;
  }

  const key = `${node},${newFlags}`;
  if (memo.has(key)) {
    return memo.get(key);
  }

  let total = 0n;
  for (const next of adj[node]) {
    total += countPathsWithFlags(next, target, adj, dac, fft, newFlags, memo);
  }
  memo.set(key, total);
  return total;
}

function solvePart1(input) {
  const { adj, index } = parseGraph(input);
  const start = index.get('you');
  const target = index.get('out');
  return countPaths(start, target, adj, new Map());
}

function solvePart2(input) {
  const { adj, index } = parseGraph(input);
  const start = index.get('svr');
  const target = index.get('out');
  const dac = index.get('dac');
  const fft = index.get('fft');
  return countPathsWithFlags(start, target, adj, dac, fft, 0, new Map());
}

module.exports = {
  solvePart1,
  solvePart2,
};
