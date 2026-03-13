# Tank Assessment

Java 21 Maven solution for the cascading radioactive tank problem.

## Problem Interpretation

There are `n` tanks arranged in order.

- Every tank receives `k` units of water per second from its own valve.
- When tank `i` becomes full, any additional water entering tank `i` immediately flows into tank `i + 1`.
- When the last tank becomes full, any additional incoming water spills into containment.
- All tanks start empty.

The required outputs are:

1. The time when the last tank starts overflowing into containment.
2. The time when every tank is full.

Both outputs are rounded down.

## Important Note About the Model

The examples imply a dynamic cascade where downstream tanks can become full before some upstream tanks do.

Example:

- Tank 2 can fill early from its own valve.
- Once tank 2 is full, its valve output continues into tank 3.
- That can make tank 4 full even while tank 1 is still filling.

Because of that, a simple prefix-capacity formula is not sufficient for the example set. This implementation follows the physical behavior described by the examples.

## Algorithm Reasoning

For a given tank, each upstream valve starts contributing to that tank only after all intermediate tanks are already full.

For tank `i`, each source valve has an activation time:

- Tank `i`'s own valve is active at time `0`.
- An upstream valve becomes active for tank `i` after every tank between that source and tank `i` has become full.

If the activation times for tank `i` are `a1, a2, ..., am`, the volume accumulated in tank `i` by time `t` is:

`k * sum(max(0, t - aj))`

The fill time of tank `i` is the smallest `t` such that this volume reaches `ci`.

The implementation keeps these activation times as a compressed monotonic structure:

- equal activation times are grouped together,
- smaller activation times are merged when a new tank fill time becomes the new blocking point,
- each group is inserted and removed at most once.

The fill time for each tank is found by binary-searching the active interval over this compressed structure.

## Complexity

- Time: `O(n log n)`
- Space: `O(n)`

This is efficient for `n = 100000`.

## Edge Cases

- `n = 1`
- very large capacities up to `10^9`
- very large cumulative fill time
- tanks filling out of order
- last tank becoming full before some earlier tank

## Project Structure

```text
tank-assessment/
├── pom.xml
├── README.md
├── src/main/java/com/cint/tanks
│   ├── Main.java
│   ├── benchmark/TankFlowBenchmark.java
│   ├── domain/TankSystem.java
│   ├── model/Result.java
│   └── service/TankFlowCalculator.java
└── src/test/java/com/cint/tanks
    └── TankFlowCalculatorTest.java
```

## Build

```bash
mvn clean compile
```

## Run

```bash
mvn exec:java -Dexec.mainClass=com.cint.tanks.Main
```

Example:

```text
4 1
30
3
7
20
```

Expected output:

```text
10 30
```

## Run Tests

```bash
mvn test
```

## Run Benchmark

```bash
mvn exec:java -Dexec.mainClass=com.cint.tanks.benchmark.TankFlowBenchmark
```
