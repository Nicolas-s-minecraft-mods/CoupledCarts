package io.github.nicolasgoyon.coupledcarts.rail;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FurnaceMinecartsTest {
    private static final double EPSILON = 1.0E-9;
    private static final FurnaceMinecarts.Stats STATS = FurnaceMinecarts.DEFAULTS;

    @Test
    void capIncreasesByTheAccelerationUpToTheMaximumSpeed() {
        double cap = 0.0;
        int ticks = 0;
        while (cap < STATS.maxSpeed()) {
            cap = FurnaceMinecarts.nextCap(cap, true, 0.01, STATS);
            ticks++;
        }
        assertEquals(STATS.maxSpeed(), cap, EPSILON);
        assertEquals(Math.ceil(STATS.maxSpeed() / STATS.acceleration() - EPSILON), ticks);
        assertEquals(STATS.maxSpeed(), FurnaceMinecarts.nextCap(cap, true, 0.01, STATS), EPSILON);
    }

    @Test
    void capStartsAgainWithNoPushOrNoMovement() {
        assertEquals(0.0, FurnaceMinecarts.nextCap(0.15, false, 0.01, STATS), EPSILON);
        assertEquals(STATS.acceleration(), FurnaceMinecarts.nextCap(0.15, true, 0.0, STATS), EPSILON);
        // The first tick of a push: the minecart has not moved yet.
        assertEquals(STATS.acceleration(), FurnaceMinecarts.nextCap(0.0, true, 0.0, STATS), EPSILON);
        assertEquals(STATS.acceleration(), FurnaceMinecarts.nextCap(0.0, true, Double.NaN, STATS), EPSILON);
    }
}
