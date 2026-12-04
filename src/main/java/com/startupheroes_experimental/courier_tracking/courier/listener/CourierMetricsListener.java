package com.startupheroes_experimental.courier_tracking.courier.listener;

import com.startupheroes_experimental.courier_tracking.courier.event.CourierProximityEvent;
import com.startupheroes_experimental.courier_tracking.monitoring.CourierMetrics;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class CourierMetricsListener {

    private final CourierMetrics courierMetrics;

    public CourierMetricsListener(CourierMetrics courierMetrics) {
        this.courierMetrics = courierMetrics;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLocationProcessed(CourierProximityEvent event) {
        courierMetrics.incrementProcessed();
    }
}
