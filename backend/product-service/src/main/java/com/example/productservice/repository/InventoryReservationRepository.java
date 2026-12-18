package com.example.productservice.repository;

import com.example.productservice.entity.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, String> {
    Optional<InventoryReservation> findByOrderId(Long orderId);
}
