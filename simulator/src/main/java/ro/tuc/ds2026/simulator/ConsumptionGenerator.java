package ro.tuc.ds2026.simulator;

import java.util.Random;


public class ConsumptionGenerator {

    private final Random random = new Random();
    private final double baseLoad;

    public ConsumptionGenerator() {
        this.baseLoad = 0.15 + random.nextDouble() * 0.20;
    }

    public double next(int hourOfDay) {
        double noise = 1 + (random.nextDouble() * 0.2 - 0.1);
        double value = baseLoad * hourFactor(hourOfDay) * noise;
        return Math.round(value * 1000) / 1000.0;
    }

    // noaptea consum mic, dimineata mediu, seara cel mai mare
    private static double hourFactor(int hour) {
        if (hour < 6) {
            return 0.4;
        }
        if (hour < 9) {
            return 1.0;
        }
        if (hour < 17) {
            return 0.7;
        }
        if (hour < 22) {
            return 1.5;
        }
        return 0.8;
    }

    public double getBaseLoad() {
        return baseLoad;
    }
}
