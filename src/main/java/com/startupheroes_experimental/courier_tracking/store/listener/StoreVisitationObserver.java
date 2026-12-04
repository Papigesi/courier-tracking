package com.startupheroes_experimental.courier_tracking.store.listener;

import com.startupheroes_experimental.courier_tracking.monitoring.StoreMetrics;
import com.startupheroes_experimental.courier_tracking.store.event.StoreVisitationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class StoreVisitationObserver {

    private final StoreMetrics storeMetrics;

    public StoreVisitationObserver(StoreMetrics storeMetrics) {
        this.storeMetrics = storeMetrics;
    }

    // Log after successful transaction commit to ensure that rollback transactions are not logged
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStoreVisitation(StoreVisitationEvent event) {
        storeMetrics.incrementEntrance();
        log.info("Courier {} entered {} store {} at {}",
                event.courierId(), event.storeName(), event.storeId(), event.visitedTime()
        );
    }
}
