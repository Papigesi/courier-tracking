package com.startupheroes_experimental.courier_tracking.store.listener;

import com.startupheroes_experimental.courier_tracking.courier.event.CourierProximityEvent;
import com.startupheroes_experimental.courier_tracking.store.service.StoreVisitationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreListenerTest {

    @Mock
    private StoreVisitationService storeVisitationService;

    @InjectMocks
    private StoreListener listener;

    @Test
    void shouldDelegateEventToStoreVisitationService() {
        CourierProximityEvent event = CourierProximityEvent.builder()
                .courierId(1L)
                .recordedAt(Instant.parse("2026-12-01T10:00:00Z"))
                .lat(38.0)
                .lng(27.0)
                .build();

        listener.onLocationUpdate(event);

        verify(storeVisitationService).checkStoreProximity(event);
    }
}
