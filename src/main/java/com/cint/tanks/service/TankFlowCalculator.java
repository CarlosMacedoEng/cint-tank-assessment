package com.cint.tanks.service;

import com.cint.tanks.domain.TankSystem;
import com.cint.tanks.model.Result;

public final class TankFlowCalculator {

    private static final double EPSILON = 1.0e-9;

    public Result calculate(TankSystem system) {
        if (system == null) {
            throw new IllegalArgumentException("system must not be null.");
        }

        int n = system.tankCount();
        double k = system.flowPerSecond();

        // Descending activation thresholds for the current target tank.
        // Each group says how many upstream valves start contributing only after that time.
        double[] thresholds = new double[n + 1];
        long[] counts = new long[n + 1];
        long[] prefixCounts = new long[n + 1];
        double[] prefixWeighted = new double[n + 1];

        int size = 1;
        thresholds[0] = 0.0d;
        counts[0] = 1L;
        rebuildPrefix(size, thresholds, counts, prefixCounts, prefixWeighted);

        double maxFillTime = 0.0d;
        double lastFillTime = 0.0d;

        for (int tankIndex = 0; tankIndex < n; tankIndex++) {
            double requiredVolume = system.capacityAt(tankIndex) / k;
            double fillTime = solveFillTime(requiredVolume, thresholds, counts, prefixCounts, prefixWeighted, size);

            lastFillTime = fillTime;
            if (fillTime > maxFillTime) {
                maxFillTime = fillTime;
            }

            size = updateActivationGroups(fillTime, thresholds, counts, size);
            rebuildPrefix(size, thresholds, counts, prefixCounts, prefixWeighted);
        }

        return new Result(floor(lastFillTime), floor(maxFillTime));
    }

    private static double solveFillTime(
            double requiredVolume,
            double[] thresholds,
            long[] counts,
            long[] prefixCounts,
            double[] prefixWeighted,
            int size
    ) {
        // Find the lowest interval that can hold the solution after enough sources become active.
        int low = 1;
        int high = size - 1;
        int intervalIndex = 0;

        while (low <= high) {
            int middle = (low + high) >>> 1;
            double volumeToPreviousThreshold = volumeToReachPreviousThreshold(
                    middle,
                    thresholds,
                    prefixCounts,
                    prefixWeighted,
                    size
            );

            if (requiredVolume <= volumeToPreviousThreshold + EPSILON) {
                intervalIndex = middle;
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }

        long activeCount = suffixCount(intervalIndex, prefixCounts, size);
        double activeWeightedThresholds = suffixWeighted(intervalIndex, prefixWeighted, size);
        return (requiredVolume + activeWeightedThresholds) / activeCount;
    }

    private static double volumeToReachPreviousThreshold(
            int intervalIndex,
            double[] thresholds,
            long[] prefixCounts,
            double[] prefixWeighted,
            int size
    ) {
        long activeCount = suffixCount(intervalIndex, prefixCounts, size);
        double activeWeightedThresholds = suffixWeighted(intervalIndex, prefixWeighted, size);
        double previousThreshold = thresholds[intervalIndex - 1];
        return activeCount * previousThreshold - activeWeightedThresholds;
    }

    private static long suffixCount(int fromIndex, long[] prefixCounts, int size) {
        return prefixCounts[size - 1] - (fromIndex == 0 ? 0L : prefixCounts[fromIndex - 1]);
    }

    private static double suffixWeighted(int fromIndex, double[] prefixWeighted, int size) {
        return prefixWeighted[size - 1] - (fromIndex == 0 ? 0.0d : prefixWeighted[fromIndex - 1]);
    }

    private static int updateActivationGroups(double fillTime, double[] thresholds, long[] counts, int size) {
        long mergedCount = 0L;

        // For the next tank, every previously active source must also pass through the tank that
        // just became full, so any earlier activation threshold below fillTime is raised to fillTime.
        while (size > 0 && thresholds[size - 1] < fillTime - EPSILON) {
            mergedCount += counts[size - 1];
            size--;
        }

        if (size > 0 && Math.abs(thresholds[size - 1] - fillTime) <= EPSILON) {
            counts[size - 1] += mergedCount;
        } else {
            thresholds[size] = fillTime;
            counts[size] = mergedCount;
            size++;
        }

        // The next tank always has its own valve active from time zero.
        if (size > 0 && Math.abs(thresholds[size - 1]) <= EPSILON) {
            counts[size - 1] += 1L;
        } else {
            thresholds[size] = 0.0d;
            counts[size] = 1L;
            size++;
        }

        return size;
    }

    private static void rebuildPrefix(
            int size,
            double[] thresholds,
            long[] counts,
            long[] prefixCounts,
            double[] prefixWeighted
    ) {
        long countSum = 0L;
        double weightedSum = 0.0d;

        for (int index = 0; index < size; index++) {
            countSum += counts[index];
            weightedSum += thresholds[index] * counts[index];
            prefixCounts[index] = countSum;
            prefixWeighted[index] = weightedSum;
        }
    }

    private static long floor(double value) {
        return (long) Math.floor(value + EPSILON);
    }
}
