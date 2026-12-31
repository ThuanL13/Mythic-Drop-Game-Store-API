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
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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
    @Test
    void getById_whenExists_shouldReturnCategory()
    {   // ARRANGE
        // Create a sample category with an existing ID.
        Category category = new Category(
                1, "Console Games", "Games for consoles");

        // Simulate the repository finding the requested category.
        when(categoryRepository.findById(1))
                .thenReturn(Optional.of(category));

        // ACT
        // Retrieve the category using its ID.
        Category result = categoryService.getById(1);

        // ASSERT
        // Verify that a category was returned.
        assertNotNull(result);

        // Verify that the category contains the expected information.
        assertEquals(1, result.getCategoryId());
        assertEquals("Console Games", result.getName());
        assertEquals("Games for consoles", result.getDescription());

        // Verify that the repository was called exactly once.
        verify(categoryRepository, times(1)).findById(1);
    }
    @Test
    void getById_whenNotExists_shouldThrowNotFoundException()
    {   // ARRANGE
        // Use an ID that does not exist in the repository.
        int categoryId = 9999;

        // Simulate the repository finding no matching category.
        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.empty());

        // ACT
        // Call the service and capture the expected exception.
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.getById(categoryId));

        // ASSERT
        // Verify that the exception contains a 404 status.
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Verify that the exception contains the correct reason.
        assertEquals("Category not found", exception.getReason());

        // Verify that the repository was called exactly once.
        verify(categoryRepository, times(1)).findById(categoryId);
    }
    @Test
    void create_shouldResetCategoryIdAndReturnSavedCategory()
    {   // ARRANGE
        // Simulate a client supplying an existing category ID.
        Category category = new Category(
                1,
                "Test Category",
                "Temporary category for testing");

        // Simulate the category returned by the database
        // after a new ID has been generated.
        Category savedCategory = new Category(
                4,
                "Test Category",
                "Temporary category for testing");

        // Simulate the repository saving the category.
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {

                    // Retrieve the category passed to save().
                    Category categoryToSave = invocation.getArgument(0);

                    // Verify the ID was reset before saving.
                    assertEquals(0, categoryToSave.getCategoryId());

                    // Verify the original information was preserved.
                    assertEquals("Test Category",
                            categoryToSave.getName());

                    assertEquals("Temporary category for testing",
                            categoryToSave.getDescription());

                    // Return the simulated saved category.
                    return savedCategory;
                });

        // ACT
        // Call the service method being tested.
        Category result = categoryService.create(category);

        // ASSERT
        // Verify the returned category is the saved category.
        assertSame(savedCategory, result);

        // Verify the generated ID and category information.
        assertEquals(4, result.getCategoryId());
        assertEquals("Test Category", result.getName());
        assertEquals("Temporary category for testing",
                result.getDescription());

        // Verify the repository saved the category exactly once.
        verify(categoryRepository, times(1)).save(category);
    }
    @Test
    void update_whenExists_shouldUpdateCategoryAndPreserveId()
    {   // ARRANGE
        // Identify the category we want to update.
        int categoryId = 1;

        // Simulate the existing category in the database.
        Category existingCategory = new Category(
                categoryId,
                "Console Games",
                "Games for consoles");

        // Simulate the updated information from the client.
        // Use a different ID to verify it is ignored.
        Category updatedCategory = new Category(
                999,
                "Updated Console Games",
                "Updated console games description");

        // Simulate finding the existing category.
        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(existingCategory));

        // Simulate saving the updated category.
        when(categoryRepository.save(existingCategory))
                .thenReturn(existingCategory);

        // ACT
        // Call the service method being tested.
        Category result = categoryService.update(
                categoryId, updatedCategory);

        // ASSERT
        // Verify the original category object is returned.
        assertSame(existingCategory, result);

        // Verify the original category ID is preserved.
        assertEquals(categoryId, result.getCategoryId());

        // Verify the name and description were updated.
        assertEquals("Updated Console Games", result.getName());

        assertEquals("Updated console games description",
                result.getDescription());

        // Verify that the correct category was retrieved.
        verify(categoryRepository, times(1))
                .findById(categoryId);

        // Verify that the existing category was saved.
        verify(categoryRepository, times(1))
                .save(same(existingCategory));
    }
    @Test
    void update_whenNotExists_shouldThrowNotFoundException()
    {   // ARRANGE
        // Use a category ID that does not exist.
        int categoryId = 9999;

        // Create the updated information supplied by the client.
        Category updatedCategory = new Category(
                categoryId,
                "Updated Test Category",
                "Updated category description");

        // Simulate the repository not finding the category.
        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.empty());

        // ACT
        // Attempt to update the nonexistent category
        // and capture the expected exception.
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.update(
                        categoryId, updatedCategory));

        // ASSERT
        // Verify that the exception contains HTTP 404.
        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        // Verify that the exception contains the correct message.
        assertEquals("Category not found",
                exception.getReason());

        // Verify that the repository searched for the correct ID.
        verify(categoryRepository, times(1))
                .findById(categoryId);

        // Verify that no category was saved because
        // the requested category does not exist.
        verify(categoryRepository, never())
                .save(any(Category.class));
    }
    @Test
    void delete_whenExists_shouldDeleteExistingCategory()
    {   // ARRANGE
        // Identify the category we want to delete.
        int categoryId = 4;

        // Simulate an existing category in the database.
        Category existingCategory = new Category(
                categoryId,
                "Test Category",
                "Temporary category for testing");

        // Simulate the repository finding the category.
        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(existingCategory));

        // ACT
        // Call the service method being tested.
        categoryService.delete(categoryId);

        // ASSERT
        // Verify that the correct category was retrieved.
        verify(categoryRepository, times(1))
                .findById(categoryId);

        // Verify that the exact existing category was deleted.
        verify(categoryRepository, times(1))
                .delete(same(existingCategory));

        // Verify that no additional repository operations occurred.
        verifyNoMoreInteractions(categoryRepository);
    }
    @Test
    void delete_whenNotExists_shouldThrowNotFoundException()
    {   // Arrange
        // Use a category ID that does not exist.
        int categoryId = 9999;

        // Simulate the repository finding no matching category.
        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.empty());

        // Act
        // Attempt to delete the nonexistent category
        // and capture the exception.
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.delete(categoryId)
        );

        // Assert
        // Verify that the exception contains a 404 status.
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Verify that the correct error message is returned.
        assertEquals("Category not found", exception.getReason());

        // Verify that the repository searched for the category.
        verify(categoryRepository).findById(categoryId);

        // Verify that no deletion was attempted.
        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void create_whenBlankName_shouldReject() {
        var category = new Category(0, "  ", "QA");
        var error = assertThrows(ResponseStatusException.class, () -> categoryService.create(category));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(categoryRepository);
    }
}
