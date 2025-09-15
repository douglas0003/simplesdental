package com.simplesdental.product.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private Product product;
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
    }

    @Test
    void testGettersAndSetters() {
        // Test all getters and setters
        assertEquals(1L, product.getId());
        assertEquals("Smartphone", product.getName());
        assertEquals("Smartphone moderno", product.getDescription());
        assertEquals(new BigDecimal("999.99"), product.getPrice());
        assertTrue(product.getStatus());
        assertEquals("PROD-001", product.getCode());
        assertEquals(Integer.valueOf(1), product.getCodeInt());
        assertEquals(category, product.getCategory());
    }

    @Test
    void testProductCreation() {
        // Given
        Product newProduct = new Product();
        newProduct.setName("New Product");
        newProduct.setDescription("New Description");
        newProduct.setPrice(new BigDecimal("100.00"));
        newProduct.setStatus(true);
        newProduct.setCategory(category);

        // Then
        assertEquals("New Product", newProduct.getName());
        assertEquals("New Description", newProduct.getDescription());
        assertEquals(new BigDecimal("100.00"), newProduct.getPrice());
        assertTrue(newProduct.getStatus());
        assertEquals(category, newProduct.getCategory());
    }

    @Test
    void testProductWithNullValues() {
        // Test product with null values
        Product nullProduct = new Product();
        assertNull(nullProduct.getId());
        assertNull(nullProduct.getName());
        assertNull(nullProduct.getDescription());
        assertNull(nullProduct.getPrice());
        assertNull(nullProduct.getStatus());
        assertNull(nullProduct.getCode());
        assertNull(nullProduct.getCodeInt());
        assertNull(nullProduct.getCategory());
    }

    @Test
    void testProductWithDifferentStatus() {
        // Test product with false status
        product.setStatus(false);
        assertFalse(product.getStatus());
    }

    @Test
    void testProductWithDifferentPrice() {
        // Test product with different price
        BigDecimal newPrice = new BigDecimal("1299.99");
        product.setPrice(newPrice);
        assertEquals(newPrice, product.getPrice());
    }

    @Test
    void testProductWithDifferentCode() {
        // Test product with different code
        product.setCode("PROD-999");
        assertEquals("PROD-999", product.getCode());
    }

    @Test
    void testProductWithDifferentCodeInt() {
        // Test product with different code int
        product.setCodeInt(999);
        assertEquals(Integer.valueOf(999), product.getCodeInt());
    }

    @Test
    void testProductWithDifferentCategory() {
        // Test product with different category
        Category newCategory = new Category();
        newCategory.setId(2L);
        newCategory.setName("Roupas");
        newCategory.setDescription("Roupas e acessórios");

        product.setCategory(newCategory);
        assertEquals(newCategory, product.getCategory());
    }
}
