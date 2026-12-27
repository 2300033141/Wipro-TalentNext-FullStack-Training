
package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.WarehouseStock;
import com.example.demo.service.WarehouseStockService;

@RestController
@RequestMapping("/api/warehouse-stock")
@CrossOrigin(origins = "http://localhost:5173")
public class WarehouseStockController {

    private final WarehouseStockService stockService;

    public WarehouseStockController(WarehouseStockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/add")
    public WarehouseStock addStock(
            @RequestParam Long productId,
            @RequestParam Long warehouseId,
            @RequestParam int quantity) {

        return stockService.addStock(productId, warehouseId, quantity);
    }

    @PostMapping("/remove")
    public WarehouseStock removeStock(
            @RequestParam Long productId,
            @RequestParam Long warehouseId,
            @RequestParam int quantity) {

        return stockService.removeStock(productId, warehouseId, quantity);
    }

    @GetMapping("/warehouse/{warehouseId}")
    public List<WarehouseStock> getStockByWarehouse(
            @PathVariable Long warehouseId) {

        return stockService.getStockByWarehouse(warehouseId);
    }

    @GetMapping("/product/{productId}")
    public List<WarehouseStock> getStockByProduct(
            @PathVariable Long productId) {

        return stockService.getStockByProduct(productId);
    }
}
