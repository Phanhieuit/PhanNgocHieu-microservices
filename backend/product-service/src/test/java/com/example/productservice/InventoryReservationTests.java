package com.example.productservice;

import com.example.productservice.dto.InventoryReservationItem;
import com.example.productservice.dto.InventoryReservationRequested;
import com.example.productservice.entity.Product;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.repository.InventoryReservationRepository;
import com.example.productservice.service.InventoryReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class InventoryReservationTests {
    @Autowired ProductRepository products;
    @Autowired InventoryReservationRepository reservations;
    @Autowired InventoryReservationService service;

    @BeforeEach void reset() {
        reservations.deleteAll();
        products.deleteAll();
    }

    @Test void reservesStockAndDuplicateEventIsIdempotent() {
        Product product = products.save(new Product("Stock item", new BigDecimal("10"), 5, "", null, null));
        var event = new InventoryReservationRequested("event-1", 101L,
                List.of(new InventoryReservationItem(product.getId(), 2)), Instant.now());
        assertEquals("RESERVED", service.reserve(event).status());
        assertEquals(3, products.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals("RESERVED", service.reserve(event).status());
        assertEquals(3, products.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(1, reservations.count());
    }

    @Test void rejectsInsufficientStockWithoutChangingQuantity() {
        Product product = products.save(new Product("Low stock", new BigDecimal("10"), 1, "", null, null));
        var event = new InventoryReservationRequested("event-2", 102L,
                List.of(new InventoryReservationItem(product.getId(), 2)), Instant.now());
        var result = service.reserve(event);
        assertEquals("REJECTED", result.status());
        assertEquals(1, products.findById(product.getId()).orElseThrow().getQuantity());
    }
}
