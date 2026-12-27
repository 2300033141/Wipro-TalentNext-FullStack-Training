
package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.WarehouseStock;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.WarehouseRepository;
import com.example.demo.repository.WarehouseStockRepository;

@Service
public class WarehouseStockService {

    private final WarehouseStockRepository stockRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public WarehouseStockService(
            WarehouseStockRepository stockRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository) {

        this.stockRepository = stockRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Transactional
    public WarehouseStock addStock(
            Long productId, Long warehouseId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than zero");
        }

        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }

        if (!warehouseRepository.existsById(warehouseId)) {
            throw new RuntimeException("Warehouse not found");
        }

        WarehouseStock stock = stockRepository
                .findByProductIdAndWarehouseId(productId, warehouseId)
                .orElse(new WarehouseStock(productId, warehouseId, 0));

        stock.setQuantity(stock.getQuantity() + quantity);

        return stockRepository.save(stock);
    }

    @Transactional
    public WarehouseStock removeStock(
            Long productId, Long warehouseId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than zero");
        }

        WarehouseStock stock = stockRepository
                .findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() ->
                        new RuntimeException("Warehouse stock not found"));

        if (stock.getQuantity() < quantity) {
            throw new RuntimeException(
                    "Insufficient warehouse stock");
        }

        stock.setQuantity(stock.getQuantity() - quantity);

        return stockRepository.save(stock);
    }

    public List<WarehouseStock> getStockByWarehouse(Long warehouseId) {
        return stockRepository.findByWarehouseId(warehouseId);
    }

    public List<WarehouseStock> getStockByProduct(Long productId) {
        return stockRepository.findByProductId(productId);
    }
}
