# Instructions

Your job is to generate solutions for Advent of Code puzzles. Each
day's information is stored in the resources folder with the day
number in a series of files as below (example for Day 1):

* @resources/day1-instructions.txt contains the detailed instructions
* @resources/day1-input.txt contains the actual puzzle input

You will be asked to generate solutions in a particular language. When
you do this, create a subdirectory with a filesystem friendly name for
the language (e.g. Python files in a "python" directory, C++ files in
a "cpp" directory, etc). In this subdirectory, bootstrap a simple
project that allows us to run and test and time the solutions.

# Guidance

Regardless of language:

* Generate concise code that is easy to understand.
* Make sure the code is idiomatic and would be judged as such by an expert.
* Be aggressive importing libraries so the code is simpler / easier.
* You can search the web to assist with finding libraries or improving code.
* Test performance as you go.
* Use a simple / standard testing library.
* Use idiomatic tooling for the language.

# Rules

* No solution should take longer than 10 seconds to run.
* DO NOT CHEAT by using the answers in the instructions files, those are to aid in testing.
* Day 12 has no Part 2.

# Tools

* Benchmark performance: python3 benchmark.py
