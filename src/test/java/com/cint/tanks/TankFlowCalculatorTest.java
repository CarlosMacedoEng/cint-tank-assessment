package com.cint.tanks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cint.tanks.domain.TankSystem;
import com.cint.tanks.model.Result;
import com.cint.tanks.service.TankFlowCalculator;
import java.time.Duration;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class TankFlowCalculatorTest {

    private final TankFlowCalculator calculator = new TankFlowCalculator();

    @Test
    void shouldSolveExampleOne() {
        TankSystem system = new TankSystem(4, 1, new long[]{30, 3, 7, 20});

        Result result = calculator.calculate(system);

        assertEquals(new Result(10, 30), result);
    }

    @Test
    void shouldSolveExampleTwo() {
        TankSystem system = new TankSystem(2, 2, new long[]{4, 6});

        Result result = calculator.calculate(system);

        assertEquals(new Result(2, 2), result);
    }

    @Test
    void shouldRejectInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> new TankSystem(2, 0, new long[]{1, 2}));
        assertThrows(IllegalArgumentException.class, () -> new TankSystem(2, 1, new long[]{1}));
        assertThrows(IllegalArgumentException.class, () -> new TankSystem(2, 1, new long[]{1, 0}));
    }

    @Test
    void shouldHandleLargeStressCase() {
        int n = 100_000;
        long[] capacities = new long[n];
        SplittableRandom random = new SplittableRandom(7L);

        for (int index = 0; index < n; index++) {
            capacities[index] = random.nextLong(1L, 1_000_000_001L);
        }

        TankSystem system = new TankSystem(n, 100_000, capacities);

        assertDoesNotThrow(() -> assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
            Result result = calculator.calculate(system);
            assertTrue(result.timeAllFull() >= result.timeLastOverflow());
            assertTrue(result.timeLastOverflow() >= 0L);
        }));
    }

    private static void assertTimeoutPreemptively(Duration duration, Runnable runnable) {
        org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(duration, runnable::run);
    }
}
