package com.cint.tanks.benchmark;

import com.cint.tanks.domain.TankSystem;
import com.cint.tanks.model.Result;
import com.cint.tanks.service.TankFlowCalculator;
import java.util.SplittableRandom;

public final class TankFlowBenchmark {

    private TankFlowBenchmark() {
    }

    public static void main(String[] args) {
        int n = 100_000;
        int k = 100_000;
        long[] capacities = new long[n];
        SplittableRandom random = new SplittableRandom(42L);

        for (int index = 0; index < n; index++) {
            capacities[index] = random.nextLong(1L, 1_000_000_001L);
        }

        TankSystem system = new TankSystem(n, k, capacities);
        TankFlowCalculator calculator = new TankFlowCalculator();

        for (int warmup = 0; warmup < 3; warmup++) {
            calculator.calculate(system);
        }

        long started = System.nanoTime();
        Result result = calculator.calculate(system);
        long elapsedNanos = System.nanoTime() - started;

        double elapsedMillis = elapsedNanos / 1_000_000.0d;
        System.out.printf(
                "n=%d, k=%d, timeLastOverflow=%d, timeAllFull=%d, runtime=%.3f ms%n",
                n,
                k,
                result.timeLastOverflow(),
                result.timeAllFull(),
                elapsedMillis
        );
    }
}
