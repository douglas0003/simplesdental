package com.simplesdental.product.controller;

import com.simplesdental.product.dto.ProductV2;
import com.simplesdental.product.model.Product;
import com.simplesdental.product.service.ProductConversionService;
import com.simplesdental.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v2/products")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Products V2", description = "Product management APIs - Version 2 with integer codes")
public class ProductV2Controller {

    private static final Logger logger = LoggerFactory.getLogger(ProductV2Controller.class);

    private final ProductService productService;
    private final ProductConversionService conversionService;

    @Autowired
    public ProductV2Controller(ProductService productService, ProductConversionService conversionService) {
        this.productService = productService;
        this.conversionService = conversionService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional
    @Operation(summary = "Get all products (V2)", description = "Retrieve all products with pagination - Version 2 API with integer codes")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ProductV2.class),
                examples = @ExampleObject(value = "[{\"id\":1,\"name\":\"Smartphone XYZ\",\"description\":\"Smartphone description\",\"price\":1299.99,\"status\":true,\"code\":1,\"category\":{\"id\":3,\"name\":\"Smartphones\"}}]"))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing token")
    })
    public ResponseEntity<List<ProductV2>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        logger.info("V2 API: Getting all products - page: {}, size: {}, sortBy: {}, sortDir: {}", 
                   page, size, sortBy, sortDir);
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productService.findAll(pageable);
        
        List<ProductV2> productsV2 = productPage.getContent().stream()
                .map(product -> {
                    if (product.getCategory() != null) {
                        Hibernate.initialize(product.getCategory());
                    }
                    return conversionService.convertToV2(product);
                })
                .collect(Collectors.toList());
        
        logger.info("V2 API: Retrieved {} products", productsV2.size());
        return ResponseEntity.ok(productsV2);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get product by ID (V2)", description = "Retrieve a specific product by ID - Version 2 API")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ProductV2> getProductById(@PathVariable Long id) {
        logger.info("V2 API: Getting product with id: {}", id);
        return productService.findById(id)
                .map(product -> {
                    if (product.getCategory() != null) {
                        Hibernate.initialize(product.getCategory());
                    }
                    ProductV2 productV2 = conversionService.convertToV2(product);
                    return ResponseEntity.ok(productV2);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create product (V2)", description = "Create a new product - Version 2 API with integer code")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Product created successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    })
    public ProductV2 createProduct(@Valid @RequestBody ProductV2 productV2) {
        logger.info("V2 API: Creating new product: {}", productV2.getName());
        Product product = conversionService.convertFromV2(productV2);
        Product savedProduct = productService.save(product);
        logger.info("V2 API: Product created with id: {} and code: {}", savedProduct.getId(), savedProduct.getCodeInt());
        return conversionService.convertToV2(savedProduct);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update product (V2)", description = "Update an existing product - Version 2 API")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product updated successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    })
    public ResponseEntity<ProductV2> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductV2 productV2) {
        logger.info("V2 API: Updating product with id: {}", id);
        return productService.findById(id)
                .map(existingProduct -> {
                    conversionService.updateProductFromV2(existingProduct, productV2);
                    existingProduct.setId(id);
                    Product updatedProduct = productService.save(existingProduct);
                    logger.info("V2 API: Product updated with id: {}", id);
                    return ResponseEntity.ok(conversionService.convertToV2(updatedProduct));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete product (V2)", description = "Delete a product - Version 2 API")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    })
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        logger.info("V2 API: Deleting product with id: {}", id);
        return productService.findById(id)
                .map(product -> {
                    productService.deleteById(id);
                    logger.info("V2 API: Product deleted with id: {}", id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
