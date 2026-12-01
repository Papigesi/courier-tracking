package com.startupheroes_experimental.courier_tracking.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class DistanceCalculationServiceTest {

    @Test
    void shouldDelegateCalculationToStrategy() {
        CalculateDistance strategy = mock(CalculateDistance.class);

        DistanceCalculationService distanceCalculationService =
                new DistanceCalculationService(strategy);

        when(strategy.calculate(38.0, 27.0, 39.0, 28.0))
                .thenReturn(150_000.0);

        double result = distanceCalculationService.calculateDistance(38.0, 27.0, 39.0, 28.0);

        assertEquals(150_000.0, result, 0.0);

        verify(strategy).calculate(38.0, 27.0, 39.0, 28.0);
    }
}
