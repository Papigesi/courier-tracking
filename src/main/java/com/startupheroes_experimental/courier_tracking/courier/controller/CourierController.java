package com.startupheroes_experimental.courier_tracking.courier.controller;

import com.startupheroes_experimental.courier_tracking.courier.dto.CourierRequestDto;
import com.startupheroes_experimental.courier_tracking.courier.dto.CourierResponseDto;
import com.startupheroes_experimental.courier_tracking.courier.dto.Geolocation;
import com.startupheroes_experimental.courier_tracking.courier.service.CourierService;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/couriers")
public class CourierController {

    private final CourierService courierService;

    public CourierController(MeterRegistry registry, CourierService courierService) {
        this.courierService = courierService;
    }

    @PostMapping("/courier-locations")
    public ResponseEntity<Void> streamData(@Valid @RequestBody Geolocation geolocation) {
        courierService.processCourier(geolocation);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<CourierResponseDto> addCourier(@Valid @RequestBody CourierRequestDto courierDto) {
        CourierResponseDto savedCourier = courierService.save(courierDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCourier);
    }

    @GetMapping("/{courierId}")
    public ResponseEntity<CourierResponseDto> getCourier(@PathVariable Long courierId) {
        CourierResponseDto courier = courierService.getCourierById(courierId);
        return ResponseEntity.ok(courier);
    }

    @GetMapping
    public ResponseEntity<Page<CourierResponseDto>> getAllCouriers(Pageable pageable) {
        Page<CourierResponseDto> couriers = courierService.getAllCouriers(pageable);
        return ResponseEntity.ok(couriers);
    }

    @GetMapping("/{courierId}/courier-total-distance")
    public ResponseEntity<Double> getCourierTotalDistance(@PathVariable Long courierId) {
        Double totalDistance = courierService.getTotalTravelDistance(courierId);
        return ResponseEntity.ok(totalDistance);
    }
}