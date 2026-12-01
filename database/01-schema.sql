CREATE TABLE courier (
    courier_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(255) NOT NULL,
    total_travel_distance DOUBLE NOT NULL DEFAULT 0.0,
    last_lat DOUBLE NOT NULL,
    last_lng DOUBLE NOT NULL,
    last_time TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (courier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE store (
    store_id BIGINT NOT NULL AUTO_INCREMENT,
    store_name VARCHAR(255) NOT NULL,
    store_latitude DOUBLE NOT NULL,
    store_longitude DOUBLE NOT NULL,
    PRIMARY KEY (store_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE courier_location (
    entity_id BIGINT NOT NULL AUTO_INCREMENT,
    courier_id BIGINT NOT NULL,
    recorded_at TIMESTAMP(6) NOT NULL,
    received_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,

    PRIMARY KEY (entity_id),

    CONSTRAINT uk_courier_recorded_at
        UNIQUE (courier_id, recorded_at),

    CONSTRAINT fk_courier_location_courier
        FOREIGN KEY (courier_id)
        REFERENCES courier (courier_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE store_visit (
    id BIGINT NOT NULL AUTO_INCREMENT,
    courier_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    visited_latitude DOUBLE NOT NULL,
    visited_longitude DOUBLE NOT NULL,
    visited_time TIMESTAMP(6) NOT NULL,

    PRIMARY KEY (id),

    INDEX idx_courier_store_visit_time(courier_id, store_id, visited_time),
    INDEX idx_store_visit_store_id (store_id),

    CONSTRAINT fk_store_visit_courier
        FOREIGN KEY (courier_id)
        REFERENCES courier (courier_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_store_visit_store
        FOREIGN KEY (store_id)
        REFERENCES store (store_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;