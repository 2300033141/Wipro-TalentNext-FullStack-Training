
package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dto.ReorderRequest;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

@Service
public class ReorderService {

    private final ProductRepository productRepository;

    public ReorderService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public int calculateReorderQuantity(Long productId, ReorderRequest request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (request.getDailyUsage() <= 0 || request.getTargetDays() <= 0) {
            throw new RuntimeException("Daily usage and target days must be positive");
        }

        int requiredStock = request.getDailyUsage() * request.getTargetDays();

        return Math.max(0, requiredStock - product.getQuantity());
    }
}
