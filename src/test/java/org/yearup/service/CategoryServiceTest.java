package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Enable Mockito support for JUnit 6.
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest
{ // Create a simulated repository to avoid accessing MySQL.
    @Mock
    private CategoryRepository categoryRepository;

    // Create a real CategoryService and inject the mocked repository.
    @InjectMocks
    private CategoryService categoryService;

    @Test
    void getAllCategories_shouldReturnAllCategories()
    {   // ARRANGE
        // Creating sample categories for the test.
        Category consoleGames = new Category(
                1, "Console Games", "Games for consoles");

        Category pcGames = new Category(
                2, "PC Games", "Games for PC");

        Category accessories = new Category(
                3, "Gaming Accessories", "Gaming equipment");

        // Store the sample categories in a list.
        List<Category> categories = List.of(
                consoleGames, pcGames, accessories);

        // Tell Mockito what the repository should return.
        when(categoryRepository.findAll()).thenReturn(categories);

        // ACT
        // Call the actual service method being tested.
        List<Category> result = categoryService.getAllCategories();

        // ASSERT
        // Verify that the returned list contains three categories.
        assertEquals(3, result.size());

        // Verify that each category has the expected name.
        assertEquals("Console Games", result.get(0).getName());
        assertEquals("PC Games", result.get(1).getName());
        assertEquals("Gaming Accessories", result.get(2).getName());

        // Verify that findAll() was called exactly once.
        verify(categoryRepository, times(1)).findAll();
    }
    @Test
    void getAllCategories_whenEmpty_shouldReturnEmptyList()
    {   // ARRANGE
        // Simulate a database containing no categories.
        when(categoryRepository.findAll()).thenReturn(List.of());

        // ACT
        // Call the actual service method.
        List<Category> result = categoryService.getAllCategories();

        // ASSERT
        // Verify that the returned list is not null.
        assertNotNull(result);

        // Verify that the returned list contains no categories.
        assertTrue(result.isEmpty());

        // Verify that the repository was called exactly once.
        verify(categoryRepository, times(1)).findAll();
    }
}