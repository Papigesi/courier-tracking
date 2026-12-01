package com.startupheroes_experimental.courier_tracking.store.controller;

import com.startupheroes_experimental.courier_tracking.exception.GlobalExceptionHandler;
import com.startupheroes_experimental.courier_tracking.exception.ResourceNotFoundException;
import com.startupheroes_experimental.courier_tracking.store.entity.Store;
import com.startupheroes_experimental.courier_tracking.store.service.StoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StoreControllerTest {

    @Mock
    private StoreService storeService;

    @InjectMocks
    private StoreController storeController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(storeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnStoreById() throws Exception {
        Store store = createStore(1L, "Migros");

        when(storeService.findById(1L)).thenReturn(store);

        mockMvc.perform(get("/api/stores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storeId").value(1))
                .andExpect(jsonPath("$.storeName").value("Migros"));

        verify(storeService).findById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenStoreDoesNotExist() throws Exception {
        when(storeService.findById(1L)).thenThrow(new ResourceNotFoundException(Store.class, 1L));

        mockMvc.perform(get("/api/stores/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.time").exists());
    }

    @Test
    void shouldReturnAllStores() throws Exception {
        List<Store> stores = List.of(
                createStore(1L, "Migros"),
                createStore(2L, "Migros Jet")
        );

        when(storeService.findAll()).thenReturn(stores);

        mockMvc.perform(get("/api/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].storeId").value(1))
                .andExpect(jsonPath("$[1].storeId").value(2));

        verify(storeService).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoStoresExist() throws Exception {
        when(storeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnBadRequestForInvalidStoreId() throws Exception {
        mockMvc.perform(get("/api/stores/abc")).andExpect(status().isBadRequest());

        verifyNoInteractions(storeService);
    }

    private Store createStore(Long id, String name) {
        return Store.builder()
                .storeId(id)
                .storeName(name)
                .storeLat(38.0)
                .storeLng(27.0)
                .build();
    }
}