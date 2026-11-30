package com.startupheroes_experimental.courier_tracking.store.service;

import com.startupheroes_experimental.courier_tracking.store.entity.Store;

import java.util.List;

public interface StoreService {
    Store findById(Long id);
    List<Store> findAll();
}
