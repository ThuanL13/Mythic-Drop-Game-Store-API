package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

// Identifies this class as a REST controller.
@RestController
// Sets the base URL for all category endpoints.
@RequestMapping("/categories")
// Allows the frontend to communicate with this controller.
@CrossOrigin
public class CategoriesController
{
    // Dependencies needed by the controller.
    private final CategoryService categoryService;
    private final ProductService productService;

    // Spring automatically injects both services.
    @Autowired
    public CategoriesController(CategoryService categoryService,
                                ProductService productService)
    {
        this.categoryService = categoryService;
        this.productService = productService;
    }
    // Handles GET requests to /categories.
    @GetMapping
    // Allows everyone to view categories without logging in.
    @PreAuthorize("permitAll()")
    public List<Category> getAll()
    {
        // Retrieve and return all categories through the service.
        return categoryService.getAllCategories();
    }
    // Handles GET requests for a specific category ID.
    @GetMapping("/{id}")
    // Allows anyone to access this endpoint.
    @PreAuthorize("permitAll()")
    public Category getById(@PathVariable int id)
    {
        // Retrieve the category using the ID from the URL.
        // The service throws a 404 if the category does not exist.
        return categoryService.getById(id);
    }
    // Retrieves all products belonging to a specific category.
    @GetMapping("/{categoryId}/products")
    @PreAuthorize("permitAll()")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        // Verify that the requested category exists.
        // Throws a 404 if the category is not found.
        categoryService.getById(categoryId);
        // Retrieve all products belonging to that category.
        return productService.listByCategoryId(categoryId);
    }
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Category addCategory(@RequestBody Category category)
    {
        // Pass the new category to the service layer
        // so it can be saved to the database.
        return categoryService.create(category);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Category updateCategory(@PathVariable("id") int categoryId,
                                   @RequestBody Category category)
    {
        // Pass the category ID and updated information
        // to the service layer.
        return categoryService.update(categoryId, category);
    }

    // add annotation to call this method for a DELETE action - the url path must include the categoryId
    // add annotation to ensure that only an ADMIN can call this function
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // delete the category by id and return status 204 No Content
        return null;
    }
}
