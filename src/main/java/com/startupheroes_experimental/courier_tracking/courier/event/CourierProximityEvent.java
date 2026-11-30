package com.startupheroes_experimental.courier_tracking.courier.event;

import lombok.Builder;

import java.time.Instant;

@Builder
public record CourierProximityEvent(
        Long courierId,
        Instant recordedAt,
        Double lat,
        Double lng
) {}
