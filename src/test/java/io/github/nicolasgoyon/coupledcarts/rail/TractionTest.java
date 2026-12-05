package io.github.nicolasgoyon.coupledcarts.rail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TractionTest {
    private static final double EPSILON = 1.0E-9;
    private static final Traction TRACTION = Traction.DEFAULTS;
    private static final LocomotiveStats FURNACE = LocomotiveStats.FURNACE_DEFAULTS;
    private static final LocomotiveStats HEAVY = LocomotiveStats.HEAVY_DEFAULTS;

    @Test
    void locomotiveAcceleratesOrBrakesWithItsAcceleration() {
        assertEquals(FURNACE.acceleration(), FURNACE.speedChange(true), EPSILON);
        assertEquals(-FURNACE.acceleration(), FURNACE.speedChange(false), EPSILON);
    }

    @Test
    void heavyLocomotiveIsFasterAndAcceleratesMore() {
        assertTrue(HEAVY.maxSpeed() > FURNACE.maxSpeed());
        assertTrue(HEAVY.acceleration() > FURNACE.acceleration());
    }

    @Test
    void tiersAreDifferentInAccelerationAndMaximumSpeed() {
        FurnaceMinecarts.Stats tier1 = FurnaceMinecarts.DEFAULTS;
        assertTrue(tier1.maxSpeed() < FURNACE.maxSpeed() && FURNACE.maxSpeed() < HEAVY.maxSpeed());
        assertTrue(tier1.acceleration() < FURNACE.acceleration() && FURNACE.acceleration() < HEAVY.acceleration());
    }

    @Test
    void railsChangeTheSpeed() {
        assertEquals(0.0, TRACTION.railForce(Traction.RailPower.NONE), EPSILON);
        assertEquals(TRACTION.poweredRailForce(), TRACTION.railForce(Traction.RailPower.POWERED), EPSILON);
        assertEquals(-TRACTION.brakeForce(), TRACTION.railForce(Traction.RailPower.UNPOWERED), EPSILON);
    }

    @Test
    void copperPoweredRailPushesLessThanThePoweredRail() {
        assertEquals(TRACTION.copperRailForce(), TRACTION.railForce(Traction.RailPower.COPPER_POWERED), EPSILON);
        assertTrue(TRACTION.railForce(Traction.RailPower.COPPER_POWERED)
                < TRACTION.railForce(Traction.RailPower.POWERED));
        assertTrue(TRACTION.railForce(Traction.RailPower.COPPER_POWERED) > 0.0);
    }

    @Test
    void speedIsBounded() {
        assertEquals(0.01, Traction.nextSpeed(0.0, 0.01, 0.0, 0.4), EPSILON);
        assertEquals(0.4, Traction.nextSpeed(0.39, 0.0, 10.0, 0.4), EPSILON);
        // A train that brakes stops and does not go back.
        assertEquals(0.0, Traction.nextSpeed(0.0, 0.01, -5.0, 0.4), EPSILON);
        assertEquals(0.0, Traction.nextSpeed(Double.NaN, 0.01, 0.0, 0.4), EPSILON);
        assertEquals(0.0, Traction.nextSpeed(0.1, 0.01, Double.POSITIVE_INFINITY, 0.4), EPSILON);
        assertEquals(0.0, Traction.nextSpeed(0.1, Double.NaN, 0.0, 0.4), EPSILON);
        assertEquals(0.0, Traction.nextSpeed(0.1, 0.01, 0.0, -1.0), EPSILON);
    }

    @Test
    void accelerationDecreasesNearTheCap() {
        assertEquals(0.1 + 0.02, Traction.nextSpeed(0.1, 0.02, 0.0, 0.4), EPSILON);
        assertEquals(0.39 + 0.01 * Traction.APPROACH, Traction.nextSpeed(0.39, 0.02, 0.0, 0.4), EPSILON);
        // The brake does not decrease near the cap.
        assertEquals(0.39 - 0.02, Traction.nextSpeed(0.39, -0.02, 0.0, 0.4), EPSILON);
    }

    @Test
    void locomotiveGetsItsTopSpeedInALimitedTime() {
        for (LocomotiveStats stats : new LocomotiveStats[] {FURNACE, HEAVY}) {
            double speed = 0.0;
            int ticks = 0;
            while (speed < 0.97 * stats.maxSpeed()) {
                speed = Traction.nextSpeed(speed, stats.speedChange(true), 0.0, stats.maxSpeed());
                assertTrue(speed <= stats.maxSpeed());
                ticks++;
            }
            assertTrue(ticks <= 40, ticks + " ticks to 97 % of the maximum speed");
        }
    }
}
