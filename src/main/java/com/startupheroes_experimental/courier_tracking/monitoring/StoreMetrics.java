package com.startupheroes_experimental.courier_tracking.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class StoreMetrics {

    private final Counter entranceCounter;
    private final Counter ignoredReentryCounter;

    public StoreMetrics(MeterRegistry registry) {
        this.entranceCounter = Counter
                .builder("store.visitation.entrance")
                .description("Number of store entrance")
                .register(registry);

        this.ignoredReentryCounter = Counter
                .builder("store.visitation.ignored.reentry")
                .description("Number of ignored reentry to the stores")
                .register(registry);
    }

    public void incrementEntrance() {
        entranceCounter.increment();
    }

    public void incrementIgnoredReentry() {
        ignoredReentryCounter.increment();
    }
}
