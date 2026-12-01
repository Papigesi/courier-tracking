package com.startupheroes_experimental.courier_tracking.courier.controller;

import com.startupheroes_experimental.courier_tracking.courier.dto.CourierRequestDto;
import com.startupheroes_experimental.courier_tracking.courier.dto.CourierResponseDto;
import com.startupheroes_experimental.courier_tracking.courier.dto.Geolocation;
import com.startupheroes_experimental.courier_tracking.courier.entity.Courier;
import com.startupheroes_experimental.courier_tracking.courier.service.CourierService;
import com.startupheroes_experimental.courier_tracking.exception.GlobalExceptionHandler;
import com.startupheroes_experimental.courier_tracking.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ExtendWith(MockitoExtension.class)
class CourierControllerTest {

    @Mock
    private CourierService courierService;

    @InjectMocks
    private CourierController courierController;

    private MockMvc mockMvc;

    private static final Long COURIER_ID = 1L;
    private static final Instant TIME = Instant.parse("2026-11-30T10:00:00Z");

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(courierController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver()
                )
                .build();
    }

    @Test
    void shouldProcessCourierLocation() throws Exception {
        mockMvc.perform(post("/api/couriers/courier-locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "courierId": 1,
                                    "time": "2026-11-30T10:00:00Z",
                                    "lat": 38.0,
                                    "lng": 27.0
                                }
                                """))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(courierService).processCourier(new Geolocation(TIME, COURIER_ID, 38.0, 27.0)
        );
    }

    @Test
    void shouldRejectInvalidCoordinates() throws Exception {
        mockMvc.perform(post("/api/couriers/courier-locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "courierId": 1,
                                    "time": "2026-11-30T10:00:00Z",
                                    "lat": 91.0,
                                    "lng": 27.0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.lat").exists());

        verifyNoInteractions(courierService);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        mockMvc.perform(post("/api/couriers/courier-locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(courierService);
    }

    @Test
    void shouldCreateCourier() throws Exception {
        CourierRequestDto request = new CourierRequestDto("Test Courier", 38.0, 27.0);

        when(courierService.save(request)).thenReturn(createCourierResponse());

        mockMvc.perform(post("/api/couriers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "Test Courier",
                                    "lat": 38.0,
                                    "lng": 27.0
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courierId").value(1))
                .andExpect(jsonPath("$.fullName").value("Test Courier"));

        verify(courierService).save(request);
    }

    @Test
    void shouldReturnCourierById() throws Exception {
        when(courierService.getCourierById(COURIER_ID)).thenReturn(createCourierResponse());

        mockMvc.perform(get("/api/couriers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courierId").value(1))
                .andExpect(jsonPath("$.fullName").value("Test Courier"))
                .andExpect(jsonPath("$.totalTravelDistance").value(0.0));

        verify(courierService).getCourierById(COURIER_ID);
    }

    @Test
    void shouldReturnNotFoundWhenCourierDoesNotExist() throws Exception {
        when(courierService.getCourierById(COURIER_ID))
                .thenThrow(new ResourceNotFoundException(Courier.class, COURIER_ID));

        mockMvc.perform(get("/api/couriers/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldRejectInvalidCourierId() throws Exception {
        mockMvc.perform(get("/api/couriers/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(courierService);
    }

    @Test
    void shouldReturnPaginatedCouriers() throws Exception {
        PageRequest pageable = PageRequest.of(0, 10);

        when(courierService.getAllCouriers(pageable))
                .thenReturn(new PageImpl<>(List.of(createCourierResponse()), pageable, 1)
                );

        mockMvc.perform(get("/api/couriers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].courierId").value(1));

        verify(courierService).getAllCouriers(pageable);
    }

    @Test
    void shouldReturnCourierTotalDistance() throws Exception {
        when(courierService.getTotalTravelDistance(COURIER_ID)).thenReturn(1500.0);

        mockMvc.perform(get("/api/couriers/1/courier-total-distance"))
                .andExpect(status().isOk())
                .andExpect(content().string("1500.0"));

        verify(courierService).getTotalTravelDistance(COURIER_ID);
    }

    // Helper method
    private CourierResponseDto createCourierResponse() {
        Courier courier = Courier.builder()
                .courierId(COURIER_ID)
                .fullName("Test Courier")
                .lastLat(38.0)
                .lastLng(27.0)
                .lastTime(TIME)
                .totalTravelDistance(0.0)
                .build();

        return CourierResponseDto.toDto(courier);
    }
}
