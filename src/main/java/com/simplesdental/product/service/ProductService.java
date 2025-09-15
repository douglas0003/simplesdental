package com.simplesdental.product.service;

import com.simplesdental.product.model.Product;
import com.simplesdental.product.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Product save(Product product) {
        if (product.getId() == null && product.getCodeInt() == null) {
            product.setCodeInt(generateNextCodeInt());
        }
        
        if (product.getCodeInt() != null && product.getCode() == null) {
            product.setCode("PROD-" + String.format("%03d", product.getCodeInt()));
        }
        
        return productRepository.save(product);
    }

    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    private Integer generateNextCodeInt() {
        return productRepository.findMaxCodeInt()
                .map(max -> max + 1)
                .orElse(1);
    }
}