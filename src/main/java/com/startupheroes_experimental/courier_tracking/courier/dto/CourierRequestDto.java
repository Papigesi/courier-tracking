package com.startupheroes_experimental.courier_tracking.courier.dto;


public record CourierRequestDto(
        String fullName,
        Double lat,
        Double lng
) {}
