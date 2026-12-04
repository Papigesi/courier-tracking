package com.startupheroes_experimental.courier_tracking.store.service;

import com.startupheroes_experimental.courier_tracking.courier.entity.Courier;
import com.startupheroes_experimental.courier_tracking.courier.entity.CourierLocation;
import com.startupheroes_experimental.courier_tracking.courier.event.CourierProximityEvent;
import com.startupheroes_experimental.courier_tracking.courier.repository.CourierLocationRepository;
import com.startupheroes_experimental.courier_tracking.courier.repository.CourierRepository;
import com.startupheroes_experimental.courier_tracking.monitoring.StoreMetrics;
import com.startupheroes_experimental.courier_tracking.store.event.StoreVisitationEvent;
import com.startupheroes_experimental.courier_tracking.store.entity.Store;
import com.startupheroes_experimental.courier_tracking.store.entity.StoreVisitation;
import com.startupheroes_experimental.courier_tracking.store.repository.StoreVisitationRepository;
import com.startupheroes_experimental.courier_tracking.strategy.DistanceCalculationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StoreVisitationServiceImpl implements StoreVisitationService {

    private static final int RADIUS = 100;
    private static final int REENTRY_SECONDS = 60;

    private final StoreService storeService;
    private final StoreVisitationRepository storeVisitRepository;
    private final DistanceCalculationService calculationService;
    private final CourierRepository courierRepository;
    private final CourierLocationRepository courierLocationRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final StoreMetrics storeMetrics;

    public StoreVisitationServiceImpl(StoreService storeService,
                                      StoreVisitationRepository storeVisitRepository,
                                      DistanceCalculationService  calculationService,
                                      CourierRepository  courierRepository,
                                      CourierLocationRepository courierLocationRepository,
                                      ApplicationEventPublisher eventPublisher,
                                      StoreMetrics storeMetrics) {
        this.storeService = storeService;
        this.storeVisitRepository = storeVisitRepository;
        this.calculationService = calculationService;
        this.courierRepository  = courierRepository;
        this.courierLocationRepository = courierLocationRepository;
        this.eventPublisher = eventPublisher;
        this.storeMetrics = storeMetrics;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void checkStoreProximity(CourierProximityEvent event) {
        // Retrieve first previous location
        CourierLocation prevLoc = courierLocationRepository.findPreviousLocation(
                event.courierId(), event.recordedAt()
        ).orElse(null);

        // Retrieve all stores to check proximity
        List<Store> stores = storeService.findAll();

        Double prevDistance = 0.0;
        for (Store store : stores) {
            Double distance = calculationService.calculateDistance(
                    event.lat(), event.lng(), store.getStoreLat(), store.getStoreLng()
            );

            // If distance is not in range 100-meter, skip it
            if (distance > RADIUS) {
                continue;
            }
            if (prevLoc != null) {
                prevDistance = calculationService.calculateDistance(
                        prevLoc.getLat(), prevLoc.getLng(), store.getStoreLat(), store.getStoreLng()
                );
            }

            // If it is already within range at the previous location, there is no need to store it again
            if (prevLoc == null || prevDistance > RADIUS) {
                if (isVisitAllowed(event, store)) {
                    saveStoreVisitation(event, store);
                } else {
                    storeMetrics.incrementIgnoredReentry();
                }
            }
        }
    }

    // Reentries to the same store's circumference within 1 minute should not count as "entrance"
    private boolean isVisitAllowed(CourierProximityEvent event, Store store) {
        StoreVisitation lastVisit = storeVisitRepository.findLastVisit(
                event.courierId(), store.getStoreId(), event.recordedAt()
        ).orElse(null);

        return lastVisit == null || !event.recordedAt().isBefore(
                lastVisit.getVisitedTime().plusSeconds(REENTRY_SECONDS));
    }

    // Save the visitation if everything is okay
    private void saveStoreVisitation(CourierProximityEvent event, Store store) {
        Courier courier = courierRepository.getReferenceById(event.courierId());

        StoreVisitation savedStore = StoreVisitation.builder()
                .courier(courier)
                .store(store)
                .visitedLat(event.lat())
                .visitedLng(event.lng())
                .visitedTime(event.recordedAt())
                .build();

        storeVisitRepository.save(savedStore);

        // Publish a successful visitation event for logging
        eventPublisher.publishEvent(StoreVisitationEvent.builder()
                .courierId(event.courierId())
                .storeId(store.getStoreId())
                .storeName(store.getStoreName())
                .visitedTime(event.recordedAt())
                .build()
        );
    }
}
