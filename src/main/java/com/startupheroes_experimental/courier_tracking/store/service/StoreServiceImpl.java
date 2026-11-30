package com.startupheroes_experimental.courier_tracking.store.service;

import com.startupheroes_experimental.courier_tracking.exception.ResourceNotFoundException;
import com.startupheroes_experimental.courier_tracking.store.entity.Store;
import com.startupheroes_experimental.courier_tracking.store.repository.StoreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StoreServiceImpl implements StoreService {

    private final StoreRepository storeRepository;

    public StoreServiceImpl(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @Override
    public Store findById(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Store.class, id)
        );
    }

    // There aren't many stores we can return; we could return a List<Store>
    @Override
    public List<Store> findAll() {
        return storeRepository.findAll();
    }
}
