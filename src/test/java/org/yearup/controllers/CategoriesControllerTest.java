package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.models.Category;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CategoriesControllerTest
{
    // Mock the services so the controller can be tested independently.
    @Mock
    private CategoryService categoryService;

    @Mock
    private ProductService productService;

    // Inject the mocked services into the real controller.
    @InjectMocks
    private CategoriesController categoriesController;

    // Simulate HTTP requests without starting the application.
    private MockMvc mockMvc;

    @BeforeEach
    void setUp()
    {
        // Configure MockMvc before each test.
        mockMvc = MockMvcBuilders
                .standaloneSetup(categoriesController)
                .build();
    }
    @Test
    void getAll_shouldReturnCategoriesAndStatus200() throws Exception
    {   // ARRANGE
        // Create sample categories for the HTTP response.
        Category consoleGames = new Category(
                1, "Console Games", "Games for consoles");

        Category pcGames = new Category(
                2, "PC Games", "Games for PC");

        Category accessories = new Category(
                3, "Gaming Accessories", "Gaming equipment");

        // Configure the mocked service to return three categories.
        when(categoryService.getAllCategories())
                .thenReturn(List.of(consoleGames, pcGames, accessories));

        // ACT AND ASSERT
        // Send a simulated GET request and verify the response.
        mockMvc.perform(get("/categories"))

                // Verify that the HTTP status is 200 OK.
                .andExpect(status().isOk())

                // Verify that the response contains three categories.
                .andExpect(jsonPath("$.length()").value(3))

                // Verify the first category's information.
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].name").value("Console Games"))
                .andExpect(jsonPath("$[0].description").value("Games for consoles"))

                // Verify the remaining category names.
                .andExpect(jsonPath("$[1].name").value("PC Games"))
                .andExpect(jsonPath("$[2].name").value("Gaming Accessories"));

        // Verify that the controller called the service exactly once.
        verify(categoryService, times(1)).getAllCategories();
    }
    @Test
    void getAll_whenEmpty_shouldReturnEmptyArrayAndStatus200()
            throws Exception
    {   // ARRANGE
        // Simulate a service returning no categories.
        when(categoryService.getAllCategories())
                .thenReturn(List.of());

        // ACT AND ASSERT
        // Send a simulated GET request.
        mockMvc.perform(get("/categories"))

                // Verify that the request was successful.
                .andExpect(status().isOk())

                // Verify that the response is a JSON array.
                .andExpect(jsonPath("$").isArray())

                // Verify that the array contains no categories.
                .andExpect(jsonPath("$.length()").value(0));

        // Verify that the service was called exactly once.
        verify(categoryService, times(1)).getAllCategories();
    }
    @Test
    void getById_whenExists_shouldReturnCategoryAndStatus200() throws Exception
    {   // ARRANGE
        // Create a sample category with an existing ID.
        Category category = new Category(
                1, "Console Games", "Games for consoles");

        // Simulate the service finding the requested category.
        when(categoryService.getById(1)).thenReturn(category);

        // ACT AND ASSERT
        // Send a simulated GET request for category ID 1.
        mockMvc.perform(get("/categories/1"))

                // Verify that the request was successful.
                .andExpect(status().isOk())

                // Verify the returned category's information.
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.name").value("Console Games"))
                .andExpect(jsonPath("$.description")
                        .value("Games for consoles"));

        // Verify that the service received the correct category ID.
        verify(categoryService, times(1)).getById(1);
    }
    @Test
    void getById_whenNotExists_shouldReturnStatus404() throws Exception
    {   // ARRANGE
        // Use a category ID that does not exist.
        int categoryId = 9999;

        // Simulate the service throwing a 404 exception.
        when(categoryService.getById(categoryId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"));

        // ACT AND ASSERT
        // Send a simulated GET request for the missing category.
        mockMvc.perform(get("/categories/{id}", categoryId))

                // Verify that the HTTP response is 404 Not Found.
                .andExpect(status().isNotFound());

        // Verify that the service received the correct category ID.
        verify(categoryService, times(1)).getById(categoryId);
    }
}