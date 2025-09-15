package com.simplesdental.product.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Eletrônicos");
        category.setDescription("Produtos eletrônicos");
    }

    @Test
    void testGettersAndSetters() {
        // Test all getters and setters
        assertEquals(1L, category.getId());
        assertEquals("Eletrônicos", category.getName());
        assertEquals("Produtos eletrônicos", category.getDescription());
    }

    @Test
    void testCategoryCreation() {
        // Given
        Category newCategory = new Category();
        newCategory.setName("New Category");
        newCategory.setDescription("New Description");

        // Then
        assertEquals("New Category", newCategory.getName());
        assertEquals("New Description", newCategory.getDescription());
    }

    @Test
    void testCategoryWithNullValues() {
        // Test category with null values
        Category nullCategory = new Category();
        assertNull(nullCategory.getId());
        assertNull(nullCategory.getName());
        assertNull(nullCategory.getDescription());
    }

    @Test
    void testCategoryWithEmptyDescription() {
        // Test category with empty description
        category.setDescription("");
        assertEquals("", category.getDescription());
    }

    @Test
    void testCategoryWithNullDescription() {
        // Test category with null description
        category.setDescription(null);
        assertNull(category.getDescription());
    }

    @Test
    void testCategoryWithDifferentName() {
        // Test category with different name
        category.setName("Roupas");
        assertEquals("Roupas", category.getName());
    }

    @Test
    void testCategoryWithLongDescription() {
        // Test category with long description
        String longDescription = "Esta é uma descrição muito longa para testar se a categoria pode armazenar descrições extensas sem problemas de validação ou truncamento.";
        category.setDescription(longDescription);
        assertEquals(longDescription, category.getDescription());
    }
}
