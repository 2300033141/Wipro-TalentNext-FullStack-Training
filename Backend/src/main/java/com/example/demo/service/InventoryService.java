
package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.InventoryTransaction;
import com.example.demo.entity.Product;
import com.example.demo.entity.WarehouseStock;

import com.example.demo.repository.InventoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.WarehouseRepository;
import com.example.demo.repository.WarehouseStockRepository;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseStockRepository warehouseStockRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository,
            WarehouseStockRepository warehouseStockRepository) {

        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.warehouseStockRepository = warehouseStockRepository;
    }

    @Transactional
    public InventoryTransaction stockIn(InventoryTransaction transaction) {

        Product product = getProduct(transaction.getProductId());

        checkWarehouse(transaction.getWarehouseId());
        checkQuantity(transaction.getQuantity());

        WarehouseStock stock = warehouseStockRepository
                .findByProductIdAndWarehouseId(
                        transaction.getProductId(),
                        transaction.getWarehouseId())
                .orElse(new WarehouseStock(
                        transaction.getProductId(),
                        transaction.getWarehouseId(),
                        0));

        stock.setQuantity(stock.getQuantity() + transaction.getQuantity());

        product.setQuantity(
                product.getQuantity() + transaction.getQuantity());

        warehouseStockRepository.save(stock);
        productRepository.save(product);

        transaction.setTransactionType("STOCK_IN");

        return inventoryRepository.save(transaction);
    }

    @Transactional
    public InventoryTransaction stockOut(InventoryTransaction transaction) {

        Product product = getProduct(transaction.getProductId());

        checkWarehouse(transaction.getWarehouseId());
        checkQuantity(transaction.getQuantity());

        WarehouseStock stock = warehouseStockRepository
                .findByProductIdAndWarehouseId(
                        transaction.getProductId(),
                        transaction.getWarehouseId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No stock available in this warehouse"));

        if (stock.getQuantity() < transaction.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient warehouse stock");
        }

        stock.setQuantity(
                stock.getQuantity() - transaction.getQuantity());

        product.setQuantity(
                product.getQuantity() - transaction.getQuantity());

        warehouseStockRepository.save(stock);
        productRepository.save(product);

        transaction.setTransactionType("STOCK_OUT");

        return inventoryRepository.save(transaction);
    }

    public List<InventoryTransaction> getAllTransactions() {
        return inventoryRepository.findAll();
    }

    public List<InventoryTransaction> getTransactionsByProduct(Long id) {
        return inventoryRepository.findByProductId(id);
    }

    public List<InventoryTransaction> getTransactionsByWarehouse(Long id) {
        return inventoryRepository.findByWarehouseId(id);
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));
    }

    private void checkWarehouse(Long id) {
        if (id == null || !warehouseRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Warehouse not found");
        }
    }

    private void checkQuantity(int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero");
        }
    }
}
