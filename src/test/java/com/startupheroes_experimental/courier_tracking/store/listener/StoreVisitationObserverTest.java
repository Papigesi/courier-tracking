package com.startupheroes_experimental.courier_tracking.store.listener;

import com.startupheroes_experimental.courier_tracking.monitoring.StoreMetrics;
import com.startupheroes_experimental.courier_tracking.store.event.StoreVisitationEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class StoreVisitationObserverTest {

    @Mock
    private StoreMetrics storeMetrics;

    @InjectMocks
    private StoreVisitationObserver storeVisitationObserver;

    @Test
    void shouldLogStoreVisitation(CapturedOutput output) {
        StoreVisitationEvent event = StoreVisitationEvent.builder()
                .courierId(1L)
                .storeId(10L)
                .storeName("Migros")
                .visitedTime(Instant.parse("2026-12-01T10:00:00Z"))
                .build();

        storeVisitationObserver.onStoreVisitation(event);

        verify(storeMetrics).incrementEntrance();

        assertThat(output.getOut()).contains(
                "Courier 1 entered Migros store 10 at 2026-12-01T10:00:00Z"
        );
    }
}
