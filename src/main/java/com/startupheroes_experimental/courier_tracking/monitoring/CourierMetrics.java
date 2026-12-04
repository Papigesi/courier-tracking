package com.startupheroes_experimental.courier_tracking.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class CourierMetrics {

    private final MeterRegistry registry;
    private final Counter duplicateCounter;
    private final Counter outOfOrderCounter;
    private final Counter processedCounter;
    private final Timer processingTimer;

    public CourierMetrics(MeterRegistry registry) {
        this.registry = registry;

        this.duplicateCounter = Counter
                .builder("courier.locations.duplicate")
                .description("Number of ignored duplicate locations")
                .register(registry);

        this.outOfOrderCounter = Counter
                .builder("courier.locations.out.of.order")
                .description("Number of out-of-order locations detected")
                .register(registry);

        this.processedCounter = Counter
                .builder("courier.locations.processed")
                .description("Number of successfully persisted locations")
                .register(registry);

        this.processingTimer = Timer
                .builder("courier.locations.processing")
                .description("Courier location processing duration")
                .publishPercentileHistogram()
                .register(registry);
    }

    public void incrementDuplicate() {
        duplicateCounter.increment();
    }

    public void incrementOutOfOrder() {
        outOfOrderCounter.increment();
    }

    public void incrementProcessed() {
        processedCounter.increment();
    }

    public Timer.Sample startProcessingTimer() {
        return Timer.start(registry);
    }

    public void stopProcessingTimer(Timer.Sample sample) {
        sample.stop(processingTimer);
    }
}
