package com.simplesdental.product.service;

import com.simplesdental.product.model.Category;
import com.simplesdental.product.repository.CategoryRepository;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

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
    void findAll_WithPageable_ShouldReturnPagedCategories() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Category> categoryPage = new PageImpl<>(categories, pageable, 2);
        when(categoryRepository.findAll(pageable)).thenReturn(categoryPage);

        // When
        Page<Category> result = categoryService.findAll(pageable);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(2, result.getTotalElements());
        verify(categoryRepository).findAll(pageable);
    }

    @Test
    void findById_WhenCategoryExists_ShouldReturnCategory() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        // When
        Optional<Category> result = categoryService.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Eletrônicos", result.get().getName());
        verify(categoryRepository).findById(1L);
    }

    @Test
    void findById_WhenCategoryNotExists_ShouldReturnEmpty() {
        // Given
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Category> result = categoryService.findById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(categoryRepository).findById(999L);
    }

    @Test
    void save_ShouldSaveAndReturnCategory() {
        // Given
        Category newCategory = new Category();
        newCategory.setName("Livros");
        newCategory.setDescription("Livros e literatura");

        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // When
        Category result = categoryService.save(newCategory);

        // Then
        assertNotNull(result);
        assertEquals("Eletrônicos", result.getName());
        verify(categoryRepository).save(newCategory);
    }

    @Test
    void deleteById_ShouldCallRepositoryDelete() {
        // Given
        doNothing().when(categoryRepository).deleteById(1L);

        // When
        categoryService.deleteById(1L);

        // Then
        verify(categoryRepository).deleteById(1L);
    }
}
