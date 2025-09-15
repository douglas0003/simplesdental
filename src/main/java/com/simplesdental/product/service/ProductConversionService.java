package com.simplesdental.product.service;

import com.simplesdental.product.dto.ProductV2;
import com.simplesdental.product.model.Product;
import org.springframework.stereotype.Service;

@Service
public class ProductConversionService {

    public ProductV2 convertToV2(Product product) {
        return new ProductV2(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getStatus(),
            product.getCodeInt(),
            product.getCategory()
        );
    }

    public Product convertFromV2(ProductV2 productV2) {
        Product product = new Product();
        product.setId(productV2.getId());
        product.setName(productV2.getName());
        product.setDescription(productV2.getDescription());
        product.setPrice(productV2.getPrice());
        product.setStatus(productV2.getStatus());
        product.setCodeInt(productV2.getCode());
        product.setCategory(productV2.getCategory());
        
        // Generate string code for v1 compatibility if needed
        if (productV2.getCode() != null) {
            product.setCode("PROD-" + String.format("%03d", productV2.getCode()));
        }
        
        return product;
    }

    public void updateProductFromV2(Product existingProduct, ProductV2 productV2) {
        existingProduct.setName(productV2.getName());
        existingProduct.setDescription(productV2.getDescription());
        existingProduct.setPrice(productV2.getPrice());
        existingProduct.setStatus(productV2.getStatus());
        existingProduct.setCodeInt(productV2.getCode());
        existingProduct.setCategory(productV2.getCategory());
        
        // Update string code for v1 compatibility
        if (productV2.getCode() != null) {
            existingProduct.setCode("PROD-" + String.format("%03d", productV2.getCode()));
        }
    }
}
