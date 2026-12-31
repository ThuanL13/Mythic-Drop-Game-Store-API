package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;
    // Constructor injection gives the service access
    // to the category repository.
    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }
    public List<Category> getAllCategories()
    {
        // Retrieve all categories from the database.
        return categoryRepository.findAll();
    }
    public Category getById(int categoryId)
    {
        // Find the category or return 404 if it does not exist.
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"));
    }
    public Category create(Category category)
    {
        validate(category);
        // Reset the ID so the database generates a new one.
        category.setCategoryId(0);

        // Save and return the newly created category.
        return categoryRepository.save(category);
    }
    public Category update(int categoryId, Category category)
    {
        // Find the existing category or throw a 404 exception.
        Category existingCategory = getById(categoryId);

        validate(category);
        // Update the existing category's information.
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());

        // Save the updated category to the database.
        return categoryRepository.save(existingCategory);
    }
    private void validate(Category category) {
        if (category == null || category.getName() == null || category.getName().isBlank() ||
                category.getName().length() > 100 ||
                (category.getDescription() != null &&
                 category.getDescription().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 65535)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category information");
        }
    }
    public void delete(int categoryId)
    {
        // Find the existing category or throw a 404 exception.
        Category existingCategory = getById(categoryId);

        // Delete the category from the database.
        categoryRepository.delete(existingCategory);
    }
}