package com.example.printshop.service;

import com.example.printshop.model.Product;
import com.example.printshop.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<Product> findAll() {
        return products.findAll(Sort.by("name"));
    }

    public List<Product> findActive() {
        return products.findByActiveTrue();
    }

    public Product findById(Long id) {
        return products.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    public Product create(Product product) {
        return products.save(product);
    }

    @Transactional
    public Product update(Long id, Product form) {
        Product existing = findById(id);
        existing.setName(form.getName());
        existing.setDescription(form.getDescription());
        existing.setUnitPrice(form.getUnitPrice());
        existing.setActive(form.isActive());
        return existing;
    }
}
