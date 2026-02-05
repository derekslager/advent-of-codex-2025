---
name: optimization-pass
description: Run an optimization pass on the code.
---

Run benchmark.py and use its output to guide optimization. In
particular, look for anomalous performance results. For example, if
the runtime for a particular day is much slower in Ruby than in
JavaScript, that's anomalous (because both have generally similar
performance properties normally). Using that as a guide, optimize the
code to reduce total runtime and give each language a fair shake.

Ensure that you test optimizations and ensure that the time has
meaningfully decreased (and we don't just "win" because of
noise/randomness).

If you find an anomoly, it is acceptable to look at more efficient
solutions in other languages for inspiration on how to optimize.

*CRITICAL*: Because Advent of Code 2025 is popular, you *should*
search the web to find published solutions / writeups in the target
language and use them to understand potential optimization patterns
that might otherwise be tricky to find.
