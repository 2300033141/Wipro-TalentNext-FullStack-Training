
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.InventoryTransaction;

public interface InventoryRepository
        extends JpaRepository<InventoryTransaction, Long> {

    List<InventoryTransaction> findByProductId(Long productId);

    List<InventoryTransaction> findByWarehouseId(Long warehouseId);

    List<InventoryTransaction> findByTransactionType(String transactionType);
}
