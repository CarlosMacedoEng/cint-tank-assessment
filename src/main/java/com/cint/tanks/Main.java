package com.cint.tanks;

import com.cint.tanks.domain.TankSystem;
import com.cint.tanks.model.Result;
import com.cint.tanks.service.TankFlowCalculator;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            TankSystem system = readSystem(reader);
            Result result = new TankFlowCalculator().calculate(system);
            System.out.println(result.timeLastOverflow() + " " + result.timeAllFull());
        }
    }

    private static TankSystem readSystem(BufferedReader reader) throws IOException {
        String header = reader.readLine();
        if (header == null || header.isBlank()) {
            throw new IllegalArgumentException("Missing first line with n and k.");
        }

        String[] parts = header.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("First line must contain exactly two integers: n and k.");
        }

        int tankCount = parsePositiveInt(parts[0], "n");
        int flowPerSecond = parsePositiveInt(parts[1], "k");
        long[] capacities = new long[tankCount];

        for (int index = 0; index < tankCount; index++) {
            String line = reader.readLine();
            if (line == null || line.isBlank()) {
                throw new IllegalArgumentException("Missing capacity for tank " + (index + 1) + ".");
            }
            capacities[index] = parsePositiveLong(line.trim(), "c" + (index + 1));
        }

        return new TankSystem(tankCount, flowPerSecond, capacities);
    }

    private static int parsePositiveInt(String value, String label) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                throw new IllegalArgumentException(label + " must be positive.");
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid integer for " + label + ": " + value, exception);
        }
    }

    private static long parsePositiveLong(String value, String label) {
        try {
            long parsed = Long.parseLong(value);
            if (parsed <= 0L) {
                throw new IllegalArgumentException(label + " must be positive.");
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid integer for " + label + ": " + value, exception);
        }
    }
}
