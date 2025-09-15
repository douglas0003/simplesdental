package com.simplesdental.product.service;

import com.simplesdental.product.model.Product;
import com.simplesdental.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(new BigDecimal("19.99"));
        product.setStatus(true);
        product.setCode("TP001");
    }

    @Test
    void shouldSaveProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product savedProduct = productService.save(product);

        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getId()).isEqualTo(1L);
        assertThat(savedProduct.getName()).isEqualTo("Test Product");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void shouldSaveNewProductWithGeneratedCode() {
        // Given
        Product newProduct = new Product();
        newProduct.setName("New Product");
        newProduct.setPrice(new BigDecimal("29.99"));
        newProduct.setStatus(true);

        when(productRepository.findMaxCodeInt()).thenReturn(Optional.of(5));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(2L);
            return p;
        });

        // When
        Product savedProduct = productService.save(newProduct);

        // Then
        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getCodeInt()).isEqualTo(6);
        assertThat(savedProduct.getCode()).isEqualTo("PROD-006");
        verify(productRepository).findMaxCodeInt();
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldGenerateFirstCodeWhenNoProductsExist() {
        // Given
        Product newProduct = new Product();
        newProduct.setName("First Product");
        newProduct.setPrice(new BigDecimal("19.99"));
        newProduct.setStatus(true);

        when(productRepository.findMaxCodeInt()).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        // When
        Product savedProduct = productService.save(newProduct);

        // Then
        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getCodeInt()).isEqualTo(1);
        assertThat(savedProduct.getCode()).isEqualTo("PROD-001");
        verify(productRepository).findMaxCodeInt();
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldGetAllProductsWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> productList = Arrays.asList(product);
        Page<Product> productPage = new PageImpl<>(productList, pageable, 1);
        
        when(productRepository.findAll(pageable)).thenReturn(productPage);

        // When
        Page<Product> result = productService.findAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Test Product");
        verify(productRepository).findAll(pageable);
    }

    @Test
    void shouldGetProductById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Optional<Product> foundProduct = productService.findById(1L);

        assertThat(foundProduct).isPresent();
        assertThat(foundProduct.get().getId()).isEqualTo(1L);
        assertThat(foundProduct.get().getName()).isEqualTo("Test Product");
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void shouldDeleteProductById() {
        doNothing().when(productRepository).deleteById(1L);

        productService.deleteById(1L);

        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void shouldSaveProductWithExistingCodeInt() {
        // Given
        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Existing Product");
        existingProduct.setPrice(new BigDecimal("29.99"));
        existingProduct.setStatus(true);
        existingProduct.setCodeInt(5);

        when(productRepository.save(any(Product.class))).thenReturn(existingProduct);

        // When
        Product savedProduct = productService.save(existingProduct);

        // Then
        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getCodeInt()).isEqualTo(5);
        assertThat(savedProduct.getCode()).isEqualTo("PROD-005");
        verify(productRepository).save(existingProduct);
        verify(productRepository, never()).findMaxCodeInt();
    }

    @Test
    void shouldSaveProductWithNullCodeIntButExistingId() {
        // Given
        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Existing Product");
        existingProduct.setPrice(new BigDecimal("29.99"));
        existingProduct.setStatus(true);
        existingProduct.setCodeInt(null);

        when(productRepository.save(any(Product.class))).thenReturn(existingProduct);

        // When
        Product savedProduct = productService.save(existingProduct);

        // Then
        assertThat(savedProduct).isNotNull();
        verify(productRepository).save(existingProduct);
        verify(productRepository, never()).findMaxCodeInt();
    }

    @Test
    void shouldSaveProductWithCodeIntButNoStringCode() {
        // Given
        Product productWithCodeInt = new Product();
        productWithCodeInt.setId(1L);
        productWithCodeInt.setName("Product with Code Int");
        productWithCodeInt.setPrice(new BigDecimal("29.99"));
        productWithCodeInt.setStatus(true);
        productWithCodeInt.setCodeInt(10);
        productWithCodeInt.setCode(null);

        when(productRepository.save(any(Product.class))).thenReturn(productWithCodeInt);

        // When
        Product savedProduct = productService.save(productWithCodeInt);

        // Then
        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getCodeInt()).isEqualTo(10);
        assertThat(savedProduct.getCode()).isEqualTo("PROD-010");
        verify(productRepository).save(productWithCodeInt);
    }
}