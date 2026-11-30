package com.startupheroes_experimental.courier_tracking.strategy;

public interface CalculateDistance {
    Double calculate(
            Double lat1, Double lng1, Double lat2, Double lng2
    );
}
