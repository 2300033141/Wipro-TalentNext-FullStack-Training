
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.WarehouseStock;

public interface WarehouseStockRepository
        extends JpaRepository<WarehouseStock, Long> {

    Optional<WarehouseStock> findByProductIdAndWarehouseId(
            Long productId, Long warehouseId);

    java.util.List<WarehouseStock> findByWarehouseId(Long warehouseId);

    java.util.List<WarehouseStock> findByProductId(Long productId);
}
