package com.startupheroes_experimental.courier_tracking.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HaversineCalculationTest {

    private static final double TOLERANCE_METERS = 0.01;

    private final CalculateDistance calculation = new HaversineCalculation();

    @Test
    void shouldReturnZeroForSamePoint() {
        double distance = calculation.calculate(
                38.4237, 27.1428,
                38.4237, 27.1428
        );

        assertEquals(0.0, distance, TOLERANCE_METERS);
    }

    @Test
    void shouldReturnSameForKnownValues() {
        double lat1 = 40.9923307;
        double lng1 = 29.1244229;
        double lat2 = 40.986106;
        double lng2 = 29.1161293;

        double expectedMeters = 982.0;
        double distance = calculation.calculate(
                lat1, lng1,
                lat2, lng2
        );

        assertEquals(expectedMeters, distance, 0.5);
    }

    @Test
    void shouldCalculateKnownDistanceAlongEquator() {
        double distance = calculation.calculate(
                0.0, 0.0,
                0.0, 1.0
        );

        assertEquals(111_195.08, distance, TOLERANCE_METERS);
    }

    @Test
    void shouldReturnSameDistanceRegardlessOfDirection() {
        double forward = calculation.calculate(
                38.4237, 27.1428,
                41.0082, 28.9784
        );

        double backward = calculation.calculate(
                41.0082, 28.9784,
                38.4237, 27.1428
        );

        assertEquals(forward, backward, TOLERANCE_METERS);
    }

    @Test
    void shouldCalculateShortDistanceAccurately() {
        double distance = calculation.calculate(
                0.0, 0.0,
                0.0, 0.0009
        );

        assertEquals(100.07557, distance, TOLERANCE_METERS);
    }

    @Test
    void shouldCalculateDistanceAcrossAntimeridian() {
        double distance = calculation.calculate(
                0.0, 179.9,
                0.0, -179.9
        );

        assertEquals(22_239.016, distance, TOLERANCE_METERS);
    }

    @Test
    void shouldCalculateDistanceBetweenAntipodalPoints() {
        double distance = calculation.calculate(
                0.0, 0.0,
                0.0, 180.0
        );

        assertEquals(20_015_114.44, distance, TOLERANCE_METERS);
    }

    @Test
    void shouldReturnFiniteDistanceForNearlyAntipodalPoints() {
        double distance = calculation.calculate(
                45.0, 0.0,
                -44.999999, 180.0
        );

        assertTrue(Double.isFinite(distance));

        assertEquals(20_015_114.44, distance, 1.0);
    }

    @Test
    void shouldReturnZeroForSamePoleWithDifferentLongitudes() {
        double distance = calculation.calculate(
                90.0, 0.0,
                90.0, 180.0
        );

        assertEquals(0.0, distance, TOLERANCE_METERS);
    }
}
