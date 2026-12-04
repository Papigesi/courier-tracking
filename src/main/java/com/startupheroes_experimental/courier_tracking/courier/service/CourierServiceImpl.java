package com.startupheroes_experimental.courier_tracking.courier.service;

import com.startupheroes_experimental.courier_tracking.courier.dto.CourierRequestDto;
import com.startupheroes_experimental.courier_tracking.courier.dto.CourierResponseDto;
import com.startupheroes_experimental.courier_tracking.courier.entity.Courier;
import com.startupheroes_experimental.courier_tracking.courier.entity.CourierLocation;
import com.startupheroes_experimental.courier_tracking.courier.dto.Geolocation;
import com.startupheroes_experimental.courier_tracking.courier.event.CourierProximityEvent;
import com.startupheroes_experimental.courier_tracking.courier.repository.CourierLocationRepository;
import com.startupheroes_experimental.courier_tracking.courier.repository.CourierRepository;
import com.startupheroes_experimental.courier_tracking.exception.ResourceNotFoundException;
import com.startupheroes_experimental.courier_tracking.monitoring.CourierMetrics;
import com.startupheroes_experimental.courier_tracking.strategy.DistanceCalculationService;
import io.micrometer.core.instrument.Timer;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;


@Service
public class CourierServiceImpl implements CourierService {

    private final CourierRepository courierRepository;
    private final CourierLocationRepository courierLocationRepository;
    private final DistanceCalculationService calculationService;
    private final ApplicationEventPublisher eventPublisher;
    private final CourierMetrics courierMetrics;

    public CourierServiceImpl(
            CourierRepository courierRepository,
            CourierLocationRepository courierLocationRepository,
            DistanceCalculationService calculationService,
            ApplicationEventPublisher  eventPublisher,
            CourierMetrics courierMetrics) {
        this.courierRepository = courierRepository;
        this.courierLocationRepository = courierLocationRepository;
        this.calculationService = calculationService;
        this.eventPublisher = eventPublisher;
        this.courierMetrics = courierMetrics;
    }

    @Override
    @PreAuthorize("""
            hasRole('ADMIN') or
            (hasRole('COURIER') and
            @courierAuthorization.owns(
                authentication.name, #geolocation.courierId()
            ))
            """)
    @Transactional
    public void processCourier(@P("geolocation") Geolocation geolocation) {
        Timer.Sample sample = courierMetrics.startProcessingTimer();

        try {
            Long courierId = geolocation.courierId();
            Courier courier = courierRepository.findByIdForUpdate(courierId)
                    .orElseThrow(() -> new ResourceNotFoundException(Courier.class, courierId));

            Instant recordedAt = geolocation.time()
                    .truncatedTo(ChronoUnit.MICROS);

            CourierLocation courierLocation = CourierLocation.builder()
                    .courier(courier)
                    .recordedAt(recordedAt)
                    .lat(geolocation.lat())
                    .lng(geolocation.lng())
                    .build();

            // If the courier has sent same data, then ignore it.
            if (courierLocationRepository.existsByCourier_CourierIdAndRecordedAt(
                    courierId, recordedAt)) {
                courierMetrics.incrementDuplicate();
                return;
            }

            // Check the data timestamp
            if (courier.getLastTime() == null) {
                updateLastLocation(courier, courierLocation);
            } else if (courierLocation.getRecordedAt().isAfter(courier.getLastTime())) {
                inOrderTimeProcess(courier,  courierLocation);
            } else {
                courierMetrics.incrementOutOfOrder();
                disorderedTimeProcess(courier, courierLocation);
            }

            courierLocationRepository.save(courierLocation);
            // If a courier enters a 100-meter radius of a Migros store, store courier to the db table
            publishProximityEvent(courierLocation);
        } finally {
            courierMetrics.stopProcessingTimer(sample);
        }
    }

    @Override
    @PreAuthorize("""
            hasRole('ADMIN') or
            (hasRole('COURIER') and
            @courierAuthorization.owns(
                authentication.name, #courierId
            ))
            """)
    public Double getTotalTravelDistance(@P("courierId") Long courierId) {
        Courier theCourier = findCourierOrThrow(courierId);
        return theCourier.getTotalTravelDistance();
    }

    @Override
    @PreAuthorize("""
            hasRole('ADMIN') or
            (hasRole('COURIER') and
            @courierAuthorization.owns(
                authentication.name, #id
            ))
            """)
    public CourierResponseDto getCourierById(@P("id") Long id) {
        Courier courier = findCourierOrThrow(id);
        return CourierResponseDto.toDto(courier);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public Page<CourierResponseDto> getAllCouriers(Pageable pageable) {
        return courierRepository.findAll(pageable)
                .map(CourierResponseDto::toDto);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CourierResponseDto save(CourierRequestDto courierDto) {
        // Save new courier
        Courier newCourier = Courier.builder()
                .fullName(courierDto.fullName())
                .lastLat(courierDto.lat())
                .lastLng(courierDto.lng())
                .lastTime(Instant.now().truncatedTo(ChronoUnit.MICROS))
                .build();
        courierRepository.save(newCourier);

        // Store new courier's first location information
        CourierLocation firstLocation = CourierLocation.builder()
                .courier(newCourier)
                .recordedAt(newCourier.getLastTime())
                .lat(newCourier.getLastLat())
                .lng(newCourier.getLastLng())
                .build();
        courierLocationRepository.save(firstLocation);

        // First location event
        publishProximityEvent(firstLocation);

        return CourierResponseDto.toDto(newCourier);
    }

    private Courier findCourierOrThrow(Long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Courier.class, id));
    }

    // Update courier's last known geolocation information
    private void updateLastLocation(Courier courier, CourierLocation courierLocation) {
        courier.setLastTime(courierLocation.getRecordedAt());
        courier.setLastLat(courierLocation.getLat());
        courier.setLastLng(courierLocation.getLng());
    }

    // If the data arrives in the correct order, it is processed directly
    private void inOrderTimeProcess(Courier courier, CourierLocation courierLocation) {
        Double distance = calculationService.calculateDistance(
                courier.getLastLat(), courier.getLastLng(), courierLocation.getLat(), courierLocation.getLng()
        );

        courier.setTotalTravelDistance(
                courier.getTotalTravelDistance() + distance
        );
        updateLastLocation(courier, courierLocation);
    }

    // If data arrives late, perform incremental distance correction
    private void disorderedTimeProcess(Courier courier, CourierLocation courierLocation) {
        CourierLocation prev = courierLocationRepository.findPreviousLocation(
                courier.getCourierId(), courierLocation.getRecordedAt()
        ).orElse(null);

        CourierLocation next = courierLocationRepository.findNextLocation(
                courier.getCourierId(), courierLocation.getRecordedAt()
        ).orElse(null);

        Double correctedDistance = courier.getTotalTravelDistance();
        if (prev != null) {
            correctedDistance += calculationService.calculateDistance(
                    prev.getLat(), prev.getLng(), courierLocation.getLat(), courierLocation.getLng()
            );
        }
        if (next != null) {
            correctedDistance +=  calculationService.calculateDistance(
                    next.getLat(), next.getLng(), courierLocation.getLat(), courierLocation.getLng()
            );
        }
        if (prev != null && next != null) {
            correctedDistance -= calculationService.calculateDistance(
                    prev.getLat(), prev.getLng(), next.getLat(), next.getLng()
            );
        }

        courier.setTotalTravelDistance(correctedDistance);
    }

    private void publishProximityEvent(CourierLocation location) {
        eventPublisher.publishEvent(CourierProximityEvent.builder()
                .courierId(location.getCourier().getCourierId())
                .recordedAt(location.getRecordedAt())
                .lat(location.getLat())
                .lng(location.getLng())
                .build()
        );
    }
}
