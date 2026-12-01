package com.startupheroes_experimental.courier_tracking.store.service;

import com.startupheroes_experimental.courier_tracking.exception.ResourceNotFoundException;
import com.startupheroes_experimental.courier_tracking.store.entity.Store;
import com.startupheroes_experimental.courier_tracking.store.repository.StoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreServiceImplTest {

    @Mock
    private StoreRepository storeRepository;

    @InjectMocks
    private StoreServiceImpl service;

    @Test
    void shouldReturnStoreById() {
        Store store = Store.builder()
                .storeId(1L)
                .storeName("Migros")
                .build();

        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));

        Store result = service.findById(1L);

        assertSame(store, result);
        verify(storeRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenStoreNotFound() {
        when(storeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class, () -> service.findById(1L)
        );

        verify(storeRepository).findById(1L);
    }

    @Test
    void shouldReturnAllStores() {
        List<Store> stores = List.of(
                Store.builder().storeId(1L).build(),
                Store.builder().storeId(2L).build()
        );

        when(storeRepository.findAll()).thenReturn(stores);

        List<Store> result = service.findAll();

        assertEquals(stores, result);
        verify(storeRepository).findAll();
    }
}
