package com.startupheroes_experimental.courier_tracking.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(Class<?> cls, Long id) {
        super(String.format("Could not find %s with %d ", cls.getSimpleName(), id));
    }
}
