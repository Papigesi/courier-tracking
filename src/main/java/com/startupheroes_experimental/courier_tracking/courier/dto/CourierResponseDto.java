package com.startupheroes_experimental.courier_tracking.courier.dto;

import com.startupheroes_experimental.courier_tracking.courier.entity.Courier;

import java.time.Instant;

public record CourierResponseDto(
        Long courierId,
        String fullName,
        Double totalTravelDistance,
        Double lastLat,
        Double lastLng,
        Instant lastTime
) {
    public static CourierResponseDto toDto(Courier courier) {
        return new CourierResponseDto(
                courier.getCourierId(),
                courier.getFullName(),
                courier.getTotalTravelDistance(),
                courier.getLastLat(),
                courier.getLastLng(),
                courier.getLastTime()
        );
    }
}
