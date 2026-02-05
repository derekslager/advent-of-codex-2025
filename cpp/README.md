# C++ Solutions

## Build

```bash
cmake -S . -B build -DCMAKE_BUILD_TYPE=Release
cmake --build build
```

## Run

```bash
./build/aoc2025 --day 1
```

## Test

```bash
ctest --test-dir build --output-on-failure
```
