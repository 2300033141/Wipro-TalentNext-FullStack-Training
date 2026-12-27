
package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Product addProduct(Product product) {

        if (repository.existsBySku(product.getSku())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Product SKU already exists");
        }

        return repository.save(product);
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    public Product getProductById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Product not found"));
    }

    public Product updateProduct(Long id, Product updated) {

        Product product = getProductById(id);

        if (!product.getSku().equals(updated.getSku())
                && repository.existsBySku(updated.getSku())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Product SKU already exists");
        }

        product.setName(updated.getName());
        product.setSku(updated.getSku());
        product.setDescription(updated.getDescription());
        product.setCategory(updated.getCategory());
        product.setPrice(updated.getPrice());
        product.setQuantity(updated.getQuantity());
        product.setMinimumStock(updated.getMinimumStock());

        return repository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        repository.delete(product);
    }

    public List<Product> searchProducts(String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    public List<Product> getLowStockProducts() {
        return repository.findAll().stream()
            .filter(p -> p.getQuantity() <= p.getMinimumStock())
            .toList();
    }
}
