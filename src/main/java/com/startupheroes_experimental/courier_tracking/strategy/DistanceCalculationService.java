package com.startupheroes_experimental.courier_tracking.strategy;

import org.springframework.stereotype.Service;

/*
Strategy pattern for distance calculation
Haversine calculation is used to measure distance between two geolocation
Other calculation formulas/algorithms can be easily added
*/
@Service
public class DistanceCalculationService {

    private final CalculateDistance calculateDistance;

    public  DistanceCalculationService(CalculateDistance calculateDistance) {
        this.calculateDistance = calculateDistance;
    }

    public Double calculateDistance(Double lat1, Double lng1, Double lat2, Double lng2) {
        return calculateDistance.calculate(lat1, lng1, lat2, lng2);
    }
}
