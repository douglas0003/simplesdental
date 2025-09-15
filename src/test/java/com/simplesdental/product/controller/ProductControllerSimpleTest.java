package com.simplesdental.product.controller;

import com.simplesdental.product.model.Category;
import com.simplesdental.product.model.Product;
import com.simplesdental.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerSimpleTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private Product testProduct;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("Electronics");
        testCategory.setDescription("Electronic products");

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Laptop");
        testProduct.setDescription("Gaming laptop");
        testProduct.setPrice(new BigDecimal("1500.00"));
        testProduct.setStatus(true);
        testProduct.setCode("PROD-001");
        testProduct.setCodeInt(1);
        testProduct.setCategory(testCategory);
    }

    @Test
    void getAllProducts_ReturnsPagedProducts() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productService.findAll(any(Pageable.class))).thenReturn(productPage);

        // When
        ResponseEntity<List<Product>> response = productController.getAllProducts(0, 10, "id", "asc");
        List<Product> result = response.getBody();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(productService).findAll(any(Pageable.class));
    }

    @Test
    void getProductById_ExistingProduct_ReturnsProduct() {
        // Given
        when(productService.findById(1L)).thenReturn(Optional.of(testProduct));

        // When
        ResponseEntity<Product> result = productController.getProductById(1L);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertEquals("Laptop", result.getBody().getName());
        verify(productService).findById(1L);
    }

    @Test
    void getProductById_NonExistingProduct_ReturnsNotFound() {
        // Given
        when(productService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Product> result = productController.getProductById(999L);

        // Then
        assertEquals(404, result.getStatusCode().value());
        verify(productService).findById(999L);
    }

    @Test
    void createProduct_ValidProduct_ReturnsCreatedProduct() {
        // Given
        when(productService.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productController.createProduct(testProduct);

        // Then
        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        verify(productService).save(any(Product.class));
    }

    @Test
    void updateProduct_ExistingProduct_ReturnsUpdatedProduct() {
        // Given
        Product updatedProduct = new Product();
        updatedProduct.setName("Updated Laptop");
        updatedProduct.setDescription("Updated gaming laptop");
        updatedProduct.setPrice(new BigDecimal("1600.00"));
        updatedProduct.setStatus(true);
        updatedProduct.setCategory(testCategory);

        when(productService.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productService.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        ResponseEntity<Product> result = productController.updateProduct(1L, updatedProduct);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertEquals("Updated Laptop", result.getBody().getName());
        verify(productService).findById(1L);
        verify(productService).save(any(Product.class));
    }

    @Test
    void updateProduct_NonExistingProduct_ReturnsNotFound() {
        // Given
        when(productService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Product> result = productController.updateProduct(999L, testProduct);

        // Then
        assertEquals(404, result.getStatusCode().value());
        verify(productService).findById(999L);
        verify(productService, never()).save(any(Product.class));
    }

    @Test
    void deleteProduct_ExistingProduct_ReturnsNoContent() {
        // Given
        when(productService.findById(1L)).thenReturn(Optional.of(testProduct));
        doNothing().when(productService).deleteById(1L);

        // When
        ResponseEntity<Void> result = productController.deleteProduct(1L);

        // Then
        assertEquals(204, result.getStatusCode().value());
        verify(productService).findById(1L);
        verify(productService).deleteById(1L);
    }

    @Test
    void deleteProduct_NonExistingProduct_ReturnsNotFound() {
        // Given
        when(productService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Void> result = productController.deleteProduct(999L);

        // Then
        assertEquals(404, result.getStatusCode().value());
        verify(productService).findById(999L);
        verify(productService, never()).deleteById(any(Long.class));
    }
}