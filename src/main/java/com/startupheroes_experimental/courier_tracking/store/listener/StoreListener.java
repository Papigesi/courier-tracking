package com.startupheroes_experimental.courier_tracking.store.listener;

import com.startupheroes_experimental.courier_tracking.courier.event.CourierProximityEvent;
import com.startupheroes_experimental.courier_tracking.store.service.StoreVisitationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class StoreListener {

    private final StoreVisitationService storeVisitationService;

    public StoreListener(StoreVisitationService storeVisitationService) {
        this.storeVisitationService = storeVisitationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void onLocationUpdate(CourierProximityEvent event) {
        storeVisitationService.checkStoreProximity(event);
    }
}
