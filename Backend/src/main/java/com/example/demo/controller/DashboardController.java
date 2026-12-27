
package com.example.demo.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.SupplierRepository;
import com.example.demo.repository.WarehouseRepository;
import com.example.demo.repository.InventoryRepository;
import com.example.demo.repository.PurchaseOrderRepository;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public DashboardController(
            ProductRepository productRepository,
            SupplierRepository supplierRepository,
            WarehouseRepository warehouseRepository,
            InventoryRepository inventoryRepository,
            PurchaseOrderRepository purchaseOrderRepository) {

        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {

        Map<String, Object> stats = new HashMap<>();

        stats.put("totalProducts", productRepository.count());
        stats.put("lowStockItems", productRepository.countLowStockProducts());
        stats.put("totalSuppliers", supplierRepository.count());
        stats.put("totalWarehouses", warehouseRepository.count());
        stats.put("totalInventoryTransactions", inventoryRepository.count());
        stats.put("totalPurchaseOrders", purchaseOrderRepository.count());

        stats.put("pendingOrders",
                purchaseOrderRepository.findAll().stream()
                        .filter(order -> "PENDING".equals(order.getStatus()))
                        .count());

        return stats;
    }
}
