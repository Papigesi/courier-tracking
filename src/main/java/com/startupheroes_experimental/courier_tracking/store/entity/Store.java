package com.startupheroes_experimental.courier_tracking.store.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="store")
public class Store {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="store_id")
    private Long storeId;

    @Column(name="store_name", nullable = false)
    private String storeName;

    @Column(name="store_latitude", nullable = false)
    private Double storeLat;

    @Column(name="store_longitude", nullable = false)
    private Double storeLng;
}
