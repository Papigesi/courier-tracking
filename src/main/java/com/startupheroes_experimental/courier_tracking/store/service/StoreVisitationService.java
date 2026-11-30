package com.startupheroes_experimental.courier_tracking.store.service;

import com.startupheroes_experimental.courier_tracking.courier.event.CourierProximityEvent;


public interface StoreVisitationService {
    void checkStoreProximity(CourierProximityEvent event);
}
