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
import org.yearup.models.Product;
import org.mockito.InOrder;
import org.springframework.http.MediaType;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;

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
    @Test
    void getProductsById_whenCategoryExists_shouldReturnProductsAndStatus200() throws Exception
    {   // ARRANGE
        // Create an existing category.
        Category category = new Category(
                1, "Console Games", "Games for consoles");

        // Create sample products belonging to the category.
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setName("The Legend of Zelda: Breath of the Wild");
        product1.setCategoryId(1);

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setName("Super Mario Odyssey");
        product2.setCategoryId(1);

        // Simulate the service finding the requested category.
        when(categoryService.getById(1)).thenReturn(category);

        // Simulate the service returning products in that category.
        when(productService.listByCategoryId(1))
                .thenReturn(List.of(product1, product2));

        // ACT AND ASSERT
        // Send a simulated GET request for products in category 1.
        mockMvc.perform(get("/categories/1/products"))

                // Verify that the request was successful.
                .andExpect(status().isOk())

                // Verify that two products were returned.
                .andExpect(jsonPath("$.length()").value(2))

                // Verify the first product's information.
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("The Legend of Zelda: Breath of the Wild"))
                .andExpect(jsonPath("$[0].categoryId").value(1))

                // Verify the second product's information.
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].name")
                        .value("Super Mario Odyssey"))
                .andExpect(jsonPath("$[1].categoryId").value(1));

        // Verify that the category is validated before retrieving products.
        InOrder inOrder = inOrder(categoryService, productService);

        inOrder.verify(categoryService).getById(1);
        inOrder.verify(productService).listByCategoryId(1);
    }
    @Test
    void getProductsById_whenCategoryNotExists_shouldReturnStatus404() throws Exception
    {   // ARRANGE
        // Use a category ID that does not exist.
        int categoryId = 9999;

        // Simulate the service throwing a 404 exception
        // when the requested category cannot be found.
        when(categoryService.getById(categoryId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"));

        // ACT AND ASSERT
        // Send a simulated GET request for products
        // belonging to the nonexistent category.
        mockMvc.perform(get("/categories/{id}/products", categoryId))

                // Verify that the response is HTTP 404 Not Found.
                .andExpect(status().isNotFound());

        // Verify that the controller attempted to validate the category.
        verify(categoryService, times(1)).getById(categoryId);

        // Verify that no product retrieval was attempted
        // because the category does not exist.
        verifyNoInteractions(productService);
    }
    @Test
    void addCategory_shouldReturnCreatedCategoryAndStatus201() throws Exception
    {   // ARRANGE
        // Simulate the category returned by the service
        // after it has been saved with a generated ID.
        Category savedCategory = new Category(
                4,
                "Test Category",
                "Temporary category for testing");

        // Simulate the service creating the category.
        when(categoryService.create(any(Category.class)))
                .thenReturn(savedCategory);

        // Create the JSON request body.
        // Using 0 because the database generates the actual category ID.
        String requestBody = """
        {
            "categoryId": 0,
            "name": "Test Category",
            "description": "Temporary category for testing"
        }
        """;

        // ACT AND ASSERT
        // Send a simulated POST request to the controller.
        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                // Verify HTTP 201 Created.
                .andExpect(status().isCreated())

                // Verify the returned category information.
                .andExpect(jsonPath("$.categoryId").value(4))
                .andExpect(jsonPath("$.name")
                        .value("Test Category"))
                .andExpect(jsonPath("$.description")
                        .value("Temporary category for testing"));

        // Capture the category passed to the service.
        ArgumentCaptor<Category> categoryCaptor =
                ArgumentCaptor.forClass(Category.class);

        // Verify the service was called exactly once
        // and capture the supplied category object.
        verify(categoryService, times(1))
                .create(categoryCaptor.capture());

        // Retrieve the captured category.
        Category capturedCategory = categoryCaptor.getValue();

        // Verify the JSON request was converted correctly
        // into a Java Category object.
        assertEquals(0, capturedCategory.getCategoryId());
        assertEquals("Test Category", capturedCategory.getName());
        assertEquals("Temporary category for testing",
                capturedCategory.getDescription());
    }
    @Test
    void updateCategory_whenExists_shouldReturnUpdatedCategoryAndStatus200() throws Exception
    {   // ARRANGE
        // Identify the category we want to update.
        int categoryId = 4;

        // Simulate the updated category returned by the service.
        Category updatedCategory = new Category(
                categoryId,
                "Updated Test Category",
                "Updated category description");

        // Simulate the service updating the existing category.
        when(categoryService.update(
                eq(categoryId), any(Category.class)))
                .thenReturn(updatedCategory);

        // Create the JSON request body.
        // Use a different ID to distinguish the request body
        // from the category ID supplied in the URL.
        String requestBody = """
            {
                "categoryId": 999,
                "name": "Updated Test Category",
                "description": "Updated category description"
            }
            """;

        // ACT AND ASSERT
        // Send a simulated PUT request to the controller.
        mockMvc.perform(put("/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                // Verify HTTP 200 OK.
                .andExpect(status().isOk())

                // Verify the returned category information.
                .andExpect(jsonPath("$.categoryId").value(4))
                .andExpect(jsonPath("$.name")
                        .value("Updated Test Category"))
                .andExpect(jsonPath("$.description")
                        .value("Updated category description"));

        // Capture the category passed to the service.
        ArgumentCaptor<Category> categoryCaptor =
                ArgumentCaptor.forClass(Category.class);

        // Verify the correct URL ID and capture the request body.
        verify(categoryService, times(1))
                .update(eq(categoryId), categoryCaptor.capture());

        // Retrieve the captured category object.
        Category capturedCategory = categoryCaptor.getValue();

        // Verify the JSON request body was converted correctly.
        assertEquals(999, capturedCategory.getCategoryId());
        assertEquals("Updated Test Category",
                capturedCategory.getName());
        assertEquals("Updated category description",
                capturedCategory.getDescription());
    }
    @Test
    void updateCategory_whenNotExists_shouldReturnStatus404() throws Exception
    {   // ARRANGE
        // Use a category ID that does not exist.
        int categoryId = 9999;

        // Simulate the service throwing a 404 exception
        // when the requested category cannot be found.
        when(categoryService.update(
                eq(categoryId), any(Category.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"));

        // Create the JSON request body.
        String requestBody = """
            {
                "categoryId": 9999,
                "name": "Updated Test Category",
                "description": "Updated category description"
            }
            """;

        // ACT AND ASSERT
        // Send a simulated PUT request for a nonexistent category.
        mockMvc.perform(put("/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                // Verify HTTP 404 Not Found.
                .andExpect(status().isNotFound());

        // Capture the category passed to the service.
        ArgumentCaptor<Category> categoryCaptor =
                ArgumentCaptor.forClass(Category.class);

        // Verify the correct category ID was passed to the service
        // and capture the supplied category object.
        verify(categoryService, times(1))
                .update(eq(categoryId), categoryCaptor.capture());

        // Retrieve the captured category.
        Category capturedCategory = categoryCaptor.getValue();

        // Verify the JSON request body was converted correctly.
        assertEquals(9999, capturedCategory.getCategoryId());
        assertEquals("Updated Test Category",
                capturedCategory.getName());
        assertEquals("Updated category description",
                capturedCategory.getDescription());
    }
    @Test
    void deleteCategory_whenExists_shouldReturnStatus204() throws Exception
    {   // ARRANGE
        // Identify the category we want to delete.
        int categoryId = 4;

        // Simulate successful category deletion.
        doNothing().when(categoryService).delete(categoryId);

        // ACT AND ASSERT
        // Send a simulated DELETE request to the controller.
        mockMvc.perform(delete("/categories/{id}", categoryId))

                // Verify HTTP 204 No Content.
                .andExpect(status().isNoContent())

                // Verify that the response body is empty.
                .andExpect(content().string(""));

        // Verify that the service was called exactly once
        // with the correct category ID.
        verify(categoryService, times(1))
                .delete(categoryId);

        // Verify that no additional service operations occurred.
        verifyNoMoreInteractions(categoryService);

        // Verify that the ProductService was not used.
        verifyNoInteractions(productService);
    }
    @Test
    void deleteCategory_whenNotExists_shouldReturnStatus404() throws Exception
    {   // ARRANGE
        // Use a category ID that does not exist.
        int categoryId = 9999;

        // Simulate the service throwing a 404 exception
        // when the requested category cannot be found.
        doThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Category not found"))
                .when(categoryService)
                .delete(categoryId);

        // ACT AND ASSERT
        // Send a simulated DELETE request
        // for a nonexistent category.
        mockMvc.perform(delete("/categories/{id}", categoryId))

                // Verify HTTP 404 Not Found.
                .andExpect(status().isNotFound());

        // Verify that the service was called exactly once
        // with the correct category ID.
        verify(categoryService, times(1))
                .delete(categoryId);

        // Verify that no additional category service
        // operations occurred.
        verifyNoMoreInteractions(categoryService);

        // Verify that the ProductService was not used.
        verifyNoInteractions(productService);
    }
}