package com.startupheroes_experimental.courier_tracking.courier.service;

import com.startupheroes_experimental.courier_tracking.courier.dto.CourierRequestDto;
import com.startupheroes_experimental.courier_tracking.courier.dto.CourierResponseDto;
import com.startupheroes_experimental.courier_tracking.courier.dto.Geolocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface CourierService {
    CourierResponseDto save(CourierRequestDto courierDto);
    CourierResponseDto getCourierById(Long id);
    Page<CourierResponseDto> getAllCouriers(Pageable pageable);
    void processCourier(Geolocation geolocation);
    Double getTotalTravelDistance(Long courierId);
}
