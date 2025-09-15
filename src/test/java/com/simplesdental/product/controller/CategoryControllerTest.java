package com.simplesdental.product.controller;

import com.simplesdental.product.model.Category;
import com.simplesdental.product.service.CategoryService;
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
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private Category category;
    private List<Category> categories;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Eletrônicos");
        category.setDescription("Produtos eletrônicos");

        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("Roupas");
        category2.setDescription("Roupas e acessórios");

        categories = Arrays.asList(category, category2);
    }

    @Test
    void getAllCategories_ShouldReturnPagedCategories() {
        // Given
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());
        Page<Category> categoryPage = new PageImpl<>(categories, pageable, 2);
        when(categoryService.findAll(any(Pageable.class))).thenReturn(categoryPage);

        // When
        ResponseEntity<List<Category>> result = categoryController.getAllCategories(0, 10, "id", "asc");

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(2, result.getBody().size());
        verify(categoryService).findAll(any(Pageable.class));
    }

    @Test
    void getCategoryById_WhenCategoryExists_ShouldReturnCategory() {
        // Given
        when(categoryService.findById(1L)).thenReturn(Optional.of(category));

        // When
        ResponseEntity<Category> result = categoryController.getCategoryById(1L);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Eletrônicos", result.getBody().getName());
        verify(categoryService).findById(1L);
    }

    @Test
    void getCategoryById_WhenCategoryNotExists_ShouldReturnNotFound() {
        // Given
        when(categoryService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Category> result = categoryController.getCategoryById(999L);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
        verify(categoryService).findById(999L);
    }

    @Test
    void createCategory_ShouldCreateAndReturnCategory() {
        // Given
        when(categoryService.save(any(Category.class))).thenReturn(category);

        // When
        Category result = categoryController.createCategory(category);

        // Then
        assertNotNull(result);
        assertEquals("Eletrônicos", result.getName());
        verify(categoryService).save(category);
    }

    @Test
    void updateCategory_WhenCategoryExists_ShouldUpdateAndReturnCategory() {
        // Given
        Category updatedCategory = new Category();
        updatedCategory.setName("Eletrônicos Premium");
        updatedCategory.setDescription("Produtos eletrônicos premium");

        when(categoryService.findById(1L)).thenReturn(Optional.of(category));
        when(categoryService.save(any(Category.class))).thenReturn(updatedCategory);

        // When
        ResponseEntity<Category> result = categoryController.updateCategory(1L, updatedCategory);

        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Eletrônicos Premium", result.getBody().getName());
        verify(categoryService).findById(1L);
        verify(categoryService).save(any(Category.class));
    }

    @Test
    void updateCategory_WhenCategoryNotExists_ShouldReturnNotFound() {
        // Given
        Category updatedCategory = new Category();
        updatedCategory.setName("Updated Category");

        when(categoryService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Category> result = categoryController.updateCategory(999L, updatedCategory);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
        verify(categoryService).findById(999L);
        verify(categoryService, never()).save(any(Category.class));
    }

    @Test
    void deleteCategory_WhenCategoryExists_ShouldDeleteAndReturnNoContent() {
        // Given
        when(categoryService.findById(1L)).thenReturn(Optional.of(category));
        doNothing().when(categoryService).deleteById(1L);

        // When
        ResponseEntity<Void> result = categoryController.deleteCategory(1L);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertNull(result.getBody());
        verify(categoryService).findById(1L);
        verify(categoryService).deleteById(1L);
    }

    @Test
    void deleteCategory_WhenCategoryNotExists_ShouldReturnNotFound() {
        // Given
        when(categoryService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Void> result = categoryController.deleteCategory(999L);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
        verify(categoryService).findById(999L);
        verify(categoryService, never()).deleteById(anyLong());
    }
}
