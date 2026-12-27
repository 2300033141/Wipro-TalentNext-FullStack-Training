
package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.*;
import com.example.demo.repository.*;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryService inventoryService;

    public PurchaseOrderService(
            PurchaseOrderRepository orderRepository,
            ProductRepository productRepository,
            SupplierRepository supplierRepository,
            WarehouseRepository warehouseRepository,
            InventoryService inventoryService) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryService = inventoryService;
    }

    public PurchaseOrder createOrder(PurchaseOrder order) {

        if (!productRepository.existsById(order.getProductId())) {
            throw new RuntimeException("Product not found");
        }

        if (!supplierRepository.existsById(order.getSupplierId())) {
            throw new RuntimeException("Supplier not found");
        }

        if (!warehouseRepository.existsById(order.getWarehouseId())) {
            throw new RuntimeException("Warehouse not found");
        }

        if (order.getQuantity() <= 0 || order.getUnitPrice() < 0) {
            throw new RuntimeException("Invalid quantity or price");
        }

        order.setStatus("PENDING");
        order.setStockAdded(false);

        return orderRepository.save(order);
    }

    public List<PurchaseOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public PurchaseOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Purchase order not found"));
    }

    @Transactional
    public PurchaseOrder updateStatus(Long id, String newStatus) {

        PurchaseOrder order = getOrderById(id);

        newStatus = newStatus.toUpperCase();

        if (!List.of("PENDING", "APPROVED", "RECEIVED", "CANCELLED")
                .contains(newStatus)) {
            throw new RuntimeException("Invalid purchase order status");
        }

        if (order.getStatus().equals("RECEIVED")
                || order.getStatus().equals("CANCELLED")) {
            throw new RuntimeException("Order is already completed");
        }

        if (newStatus.equals("RECEIVED")) {

            if (!order.isStockAdded()) {

                InventoryTransaction transaction =
                        new InventoryTransaction();

                transaction.setProductId(order.getProductId());
                transaction.setWarehouseId(order.getWarehouseId());
                transaction.setQuantity(order.getQuantity());
                transaction.setRemarks(
                        "Purchase order received #" + order.getId());

                inventoryService.stockIn(transaction);

                order.setStockAdded(true);
            }
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }
}
