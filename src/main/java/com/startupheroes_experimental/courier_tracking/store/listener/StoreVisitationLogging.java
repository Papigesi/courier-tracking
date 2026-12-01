package com.startupheroes_experimental.courier_tracking.store.listener;

import com.startupheroes_experimental.courier_tracking.store.event.StoreVisitationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class StoreVisitationLogging {

    // Log after successful transaction commit to ensure that rollback transactions are not logged
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStoreVisitation(StoreVisitationEvent event) {
        log.info("Courier {} entered {} store {} at {}",
                event.courierId(), event.storeName(), event.storeId(), event.visitedTime()
        );
    }
}
