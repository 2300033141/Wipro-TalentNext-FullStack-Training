
package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.demo.entity.InventoryTransaction;
import com.example.demo.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "http://localhost:5173")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @PostMapping("/stock-in")
    public InventoryTransaction stockIn(
            @Valid @RequestBody InventoryTransaction transaction) {
        return service.stockIn(transaction);
    }

    @PostMapping("/stock-out")
    public InventoryTransaction stockOut(
            @Valid @RequestBody InventoryTransaction transaction) {
        return service.stockOut(transaction);
    }

    @GetMapping("/transactions")
    public List<InventoryTransaction> getAllTransactions() {
        return service.getAllTransactions();
    }

    @GetMapping("/product/{id}")
    public List<InventoryTransaction> getByProduct(@PathVariable Long id) {
        return service.getTransactionsByProduct(id);
    }

    @GetMapping("/warehouse/{id}")
    public List<InventoryTransaction> getByWarehouse(@PathVariable Long id) {
        return service.getTransactionsByWarehouse(id);
    }
}
