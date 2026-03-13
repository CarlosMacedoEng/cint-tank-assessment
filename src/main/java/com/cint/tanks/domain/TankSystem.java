package com.cint.tanks.domain;

import java.util.Arrays;

public final class TankSystem {

    private final int tankCount;
    private final int flowPerSecond;
    private final long[] capacities;

    public TankSystem(int tankCount, int flowPerSecond, long[] capacities) {
        if (tankCount <= 0) {
            throw new IllegalArgumentException("tankCount must be positive.");
        }
        if (flowPerSecond <= 0) {
            throw new IllegalArgumentException("flowPerSecond must be positive.");
        }
        if (capacities == null || capacities.length != tankCount) {
            throw new IllegalArgumentException("capacities length must match tankCount.");
        }

        this.capacities = Arrays.copyOf(capacities, capacities.length);
        for (int index = 0; index < this.capacities.length; index++) {
            if (this.capacities[index] <= 0L) {
                throw new IllegalArgumentException("Capacity at index " + index + " must be positive.");
            }
        }

        this.tankCount = tankCount;
        this.flowPerSecond = flowPerSecond;
    }

    public int tankCount() {
        return tankCount;
    }

    public int flowPerSecond() {
        return flowPerSecond;
    }

    public long[] capacities() {
        return Arrays.copyOf(capacities, capacities.length);
    }

    public long capacityAt(int index) {
        return capacities[index];
    }
}
