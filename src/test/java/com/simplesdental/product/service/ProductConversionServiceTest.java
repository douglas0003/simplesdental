package com.simplesdental.product.service;

import com.simplesdental.product.dto.ProductV2;
import com.simplesdental.product.model.Category;
import com.simplesdental.product.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductConversionServiceTest {

    @InjectMocks
    private ProductConversionService productConversionService;

    private Product product;
    private ProductV2 productV2;
    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Eletrônicos");
        category.setDescription("Produtos eletrônicos");

        product = new Product();
        product.setId(1L);
        product.setName("Smartphone");
        product.setDescription("Smartphone moderno");
        product.setPrice(new BigDecimal("999.99"));
        product.setStatus(true);
        product.setCode("PROD-001");
        product.setCodeInt(1);
        product.setCategory(category);

        productV2 = new ProductV2();
        productV2.setId(1L);
        productV2.setName("Smartphone");
        productV2.setDescription("Smartphone moderno");
        productV2.setPrice(new BigDecimal("999.99"));
        productV2.setStatus(true);
        productV2.setCode(1);
        productV2.setCategory(category);
    }

    @Test
    void convertToV2_ShouldConvertProductToProductV2() {
        // When
        ProductV2 result = productConversionService.convertToV2(product);

        // Then
        assertNotNull(result);
        assertEquals(product.getId(), result.getId());
        assertEquals(product.getName(), result.getName());
        assertEquals(product.getDescription(), result.getDescription());
        assertEquals(product.getPrice(), result.getPrice());
        assertEquals(product.getStatus(), result.getStatus());
        assertEquals(product.getCodeInt(), result.getCode());
        assertEquals(product.getCategory(), result.getCategory());
    }

    @Test
    void convertToV2_WithNullCodeInt_ShouldSetCodeToNull() {
        // Given
        product.setCodeInt(null);

        // When
        ProductV2 result = productConversionService.convertToV2(product);

        // Then
        assertNotNull(result);
        assertNull(result.getCode());
    }

    @Test
    void convertFromV2_ShouldConvertProductV2ToProduct() {
        // When
        Product result = productConversionService.convertFromV2(productV2);

        // Then
        assertNotNull(result);
        assertEquals(productV2.getId(), result.getId());
        assertEquals(productV2.getName(), result.getName());
        assertEquals(productV2.getDescription(), result.getDescription());
        assertEquals(productV2.getPrice(), result.getPrice());
        assertEquals(productV2.getStatus(), result.getStatus());
        assertEquals(productV2.getCode(), result.getCodeInt());
        assertEquals(productV2.getCategory(), result.getCategory());
        assertEquals("PROD-001", result.getCode()); // String code should be generated
    }

    @Test
    void convertFromV2_WithNullCode_ShouldSetCodeIntToNull() {
        // Given
        productV2.setCode(null);

        // When
        Product result = productConversionService.convertFromV2(productV2);

        // Then
        assertNotNull(result);
        assertNull(result.getCodeInt());
    }

    @Test
    void updateProductFromV2_ShouldUpdateProductFields() {
        // Given
        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Old Name");
        existingProduct.setDescription("Old Description");
        existingProduct.setPrice(new BigDecimal("100.00"));
        existingProduct.setStatus(false);
        existingProduct.setCodeInt(999);

        ProductV2 updatedProductV2 = new ProductV2();
        updatedProductV2.setName("New Name");
        updatedProductV2.setDescription("New Description");
        updatedProductV2.setPrice(new BigDecimal("200.00"));
        updatedProductV2.setStatus(true);
        updatedProductV2.setCode(100);
        updatedProductV2.setCategory(category);

        // When
        productConversionService.updateProductFromV2(existingProduct, updatedProductV2);

        // Then
        assertEquals("New Name", existingProduct.getName());
        assertEquals("New Description", existingProduct.getDescription());
        assertEquals(new BigDecimal("200.00"), existingProduct.getPrice());
        assertTrue(existingProduct.getStatus());
        assertEquals(Integer.valueOf(100), existingProduct.getCodeInt());
        assertEquals(category, existingProduct.getCategory());
    }

    @Test
    void updateProductFromV2_WithNullFields_ShouldUpdateAllFields() {
        // Given
        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Original Name");
        existingProduct.setDescription("Original Description");
        existingProduct.setPrice(new BigDecimal("100.00"));
        existingProduct.setStatus(true);
        existingProduct.setCodeInt(1);

        ProductV2 updatedProductV2 = new ProductV2();
        updatedProductV2.setName(null);
        updatedProductV2.setDescription("Updated Description");
        updatedProductV2.setPrice(null);
        updatedProductV2.setStatus(null);
        updatedProductV2.setCode(null);

        // When
        productConversionService.updateProductFromV2(existingProduct, updatedProductV2);

        // Then
        assertNull(existingProduct.getName()); // Should be updated to null
        assertEquals("Updated Description", existingProduct.getDescription());
        assertNull(existingProduct.getPrice()); // Should be updated to null
        assertNull(existingProduct.getStatus()); // Should be updated to null
        assertNull(existingProduct.getCodeInt()); // Should be updated to null
    }
}
