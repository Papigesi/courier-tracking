package com.startupheroes_experimental.courier_tracking.store;

import lombok.Builder;

import java.time.Instant;

@Builder
public record StoreVisitationEvent(
        Long courierId,
        Long storeId,
        String storeName,
        Instant visitedTime
) {}
