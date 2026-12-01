package com.startupheroes_experimental.courier_tracking.store.listener;

import com.startupheroes_experimental.courier_tracking.store.event.StoreVisitationEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class StoreVisitationLoggingTest {

    private final StoreVisitationLogging listener = new StoreVisitationLogging();

    @Test
    void shouldLogStoreVisitation(CapturedOutput output) {
        StoreVisitationEvent event = StoreVisitationEvent.builder()
                .courierId(1L)
                .storeId(10L)
                .storeName("Migros")
                .visitedTime(Instant.parse("2026-12-01T10:00:00Z"))
                .build();

        listener.onStoreVisitation(event);

        assertThat(output.getOut()).contains(
                "Courier 1 entered Migros store 10 at 2026-12-01T10:00:00Z"
        );
    }
}
