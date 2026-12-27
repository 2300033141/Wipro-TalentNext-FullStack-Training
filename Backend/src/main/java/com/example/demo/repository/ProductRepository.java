
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByQuantityLessThanEqual(int quantity);

    boolean existsBySku(String sku);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.quantity <= p.minimumStock")
    long countLowStockProducts();
}
