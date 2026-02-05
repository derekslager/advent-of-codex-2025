function bestNumber(line, keepDigits) {
  const digits = [...line.trim()].filter((ch) => ch >= '0' && ch <= '9');
  if (digits.length === 0) {
    return 0n;
  }

  const n = digits.length;
  if (keepDigits >= n) {
    return BigInt(digits.join(''));
  }

  let remove = n - keepDigits;
  const stack = [];

  for (const ch of digits) {
    while (remove > 0 && stack.length > 0 && stack[stack.length - 1] < ch) {
      stack.pop();
      remove -= 1;
    }
    stack.push(ch);
  }

  if (stack.length > keepDigits) {
    stack.length = keepDigits;
  }

  return BigInt(stack.join(''));
}

function solvePart1(input) {
  let total = 0n;
  for (const line of input.split(/\n+/)) {
    if (!line.trim()) continue;
    total += bestNumber(line, 2);
  }
  return total;
}

function solvePart2(input) {
  let total = 0n;
  for (const line of input.split(/\n+/)) {
    if (!line.trim()) continue;
    total += bestNumber(line, 12);
  }
  return total;
}

module.exports = {
  solvePart1,
  solvePart2,
};
