package com.startupheroes_experimental.courier_tracking.strategy;

import org.springframework.stereotype.Component;

@Component
public class HaversineCalculation implements CalculateDistance {
    private static final double EARTH_RADIUS_METERS = 6_371_008.8;

    @Override
    public Double calculate(Double lat1, Double lng1, Double lat2, Double lng2) {
        double latitude1 = Math.toRadians(lat1);
        double latitude2 = Math.toRadians(lat2);
        double latitudeDifference = Math.toRadians(lat2 - lat1);
        double longitudeDifference = Math.toRadians(lng2 - lng1);

        double sinHalfLatitude = Math.sin(latitudeDifference / 2.0);
        double sinHalfLongitude = Math.sin(longitudeDifference / 2.0);
        double haversine = sinHalfLatitude * sinHalfLatitude
                + Math.cos(latitude1) * Math.cos(latitude2) * sinHalfLongitude * sinHalfLongitude;

        // Rounding can push the value outside [0, 1] for nearly antipodal points.
        double clamped = Math.clamp(haversine, 0.0, 1.0);
        double centralAngle = 2.0 * Math.atan2(Math.sqrt(clamped), Math.sqrt(1.0 - clamped));
        return EARTH_RADIUS_METERS * centralAngle;
    }
}
