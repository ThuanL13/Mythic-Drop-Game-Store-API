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

    // the url to return all products in category 1 would look like this
    // https://localhost:8080/categories/1/products
    @GetMapping("{categoryId}/products")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        // get a list of product by categoryId
        return null;
    }

    // add annotation to call this method for a POST action
    // add annotation to ensure that only an ADMIN can call this function
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        // insert the category and return it with status 201 Created
        return null;
    }

    // add annotation to call this method for a PUT (update) action - the url path must include the categoryId
    // add annotation to ensure that only an ADMIN can call this function
    public Category updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        // update the category by id and return the updated category (200 OK)
        return null;
    }


    // add annotation to call this method for a DELETE action - the url path must include the categoryId
    // add annotation to ensure that only an ADMIN can call this function
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // delete the category by id and return status 204 No Content
        return null;
    }
}
