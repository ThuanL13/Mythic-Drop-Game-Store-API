package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.models.Product;
import org.yearup.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProductsControllerTest
{   // Mock the service layer so the controller can be
    // tested without accessing the actual database.
    @Mock
    private ProductService productService;

    // Create the actual controller and inject
    // the mocked ProductService dependency.
    @InjectMocks
    private ProductsController productsController;

    // Simulate HTTP requests without starting
    // the Spring Boot application server.
    private MockMvc mockMvc;

    // Runs setup before every test
    @BeforeEach
    void setUp()
    {   // Initialize MockMvc before each test.
        mockMvc = MockMvcBuilders
                .standaloneSetup(productsController)
                .build();
    }
    @Test
    void search_whenNoFilters_shouldReturnAllProductsAndStatus200() throws Exception
    {   // Arrange: Create a featured console game.
        Product featuredProduct = new Product();
        featuredProduct.setProductId(1);
        featuredProduct.setName("Featured Console Game");
        featuredProduct.setPrice(new BigDecimal("59.99"));
        featuredProduct.setCategoryId(1);
        featuredProduct.setSubCategory("Adventure");
        featuredProduct.setFeatured(true);

        // Create a non-featured PC game.
        Product nonFeaturedProduct = new Product();
        nonFeaturedProduct.setProductId(2);
        nonFeaturedProduct.setName("Non-Featured PC Game");
        nonFeaturedProduct.setPrice(new BigDecimal("39.99"));
        nonFeaturedProduct.setCategoryId(2);
        nonFeaturedProduct.setSubCategory("Action");
        nonFeaturedProduct.setFeatured(false);

        // Mock the service to return both products
        // when no search filters are provided.
        when(productService.search(null, null, null, null))
                .thenReturn(List.of(featuredProduct, nonFeaturedProduct));

        // Act and Assert: Send a GET request to /products
        // and verify the HTTP status and JSON response.
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name").value("Featured Console Game"))
                .andExpect(jsonPath("$[0].price").value(59.99))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].subCategory").value("Adventure"))
                .andExpect(jsonPath("$[0].featured").value(true))
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].name").value("Non-Featured PC Game"))
                .andExpect(jsonPath("$[1].price").value(39.99))
                .andExpect(jsonPath("$[1].categoryId").value(2))
                .andExpect(jsonPath("$[1].subCategory").value("Action"))
                .andExpect(jsonPath("$[1].featured").value(false));

        // Verify that the controller called the service
        // exactly once without applying any filters.
        verify(productService, times(1))
                .search(null, null, null, null);

        // Verify that no unexpected service calls occurred.
        verifyNoMoreInteractions(productService);
    }
    @Test
    void search_whenCategoryProvided_shouldReturnCategoryProductsAndStatus200() throws Exception
    {   // Arrange: Set the selected category ID.
        int categoryId = 1;

        // Create a featured console game.
        Product featuredProduct = new Product();
        featuredProduct.setProductId(1);
        featuredProduct.setName("Featured Console Game");
        featuredProduct.setPrice(new BigDecimal("59.99"));
        featuredProduct.setCategoryId(categoryId);
        featuredProduct.setSubCategory("Adventure");
        featuredProduct.setFeatured(true);

        // Create a non-featured console game.
        Product nonFeaturedProduct = new Product();
        nonFeaturedProduct.setProductId(2);
        nonFeaturedProduct.setName("Non-Featured Console Game");
        nonFeaturedProduct.setPrice(new BigDecimal("39.99"));
        nonFeaturedProduct.setCategoryId(categoryId);
        nonFeaturedProduct.setSubCategory("Action");
        nonFeaturedProduct.setFeatured(false);

        // Mock the service to return products belonging
        // to the selected category.
        when(productService.search(categoryId, null, null, null))
                .thenReturn(List.of(featuredProduct, nonFeaturedProduct));

        // Act and Assert: Send a GET request with
        // the category query parameter.
        mockMvc.perform(get("/products").param("cat", String.valueOf(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("Featured Console Game"))
                .andExpect(jsonPath("$[0].price").value(59.99))
                .andExpect(jsonPath("$[0].categoryId")
                        .value(categoryId))
                .andExpect(jsonPath("$[0].featured").value(true))
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].name")
                        .value("Non-Featured Console Game"))
                .andExpect(jsonPath("$[1].price").value(39.99))
                .andExpect(jsonPath("$[1].categoryId")
                        .value(categoryId))
                .andExpect(jsonPath("$[1].featured").value(false));

        // Verify that the controller passed the category ID
        // and left all other search filters as null.
        verify(productService, times(1))
                .search(categoryId, null, null, null);

        // Verify that no unexpected service calls occurred.
        verifyNoMoreInteractions(productService);
    }
    @Test
    void search_whenMinPriceProvided_shouldReturnMatchingProductsAndStatus200() throws Exception
    {   // Arrange: Set the minimum price filter.
        BigDecimal minPrice = new BigDecimal("40.00");

        // Create a non-featured product priced exactly
        // at the minimum price.
        Product standardProduct = new Product();
        standardProduct.setProductId(1);
        standardProduct.setName("Standard Game");
        standardProduct.setPrice(new BigDecimal("40.00"));
        standardProduct.setCategoryId(1);
        standardProduct.setSubCategory("Adventure");
        standardProduct.setFeatured(false);

        // Create a featured product priced above
        // the minimum price.
        Product premiumProduct = new Product();
        premiumProduct.setProductId(2);
        premiumProduct.setName("Premium Game");
        premiumProduct.setPrice(new BigDecimal("59.99"));
        premiumProduct.setCategoryId(2);
        premiumProduct.setSubCategory("Action");
        premiumProduct.setFeatured(true);

        // Mock the service to return products priced
        // at or above the minimum price.
        when(productService.search(null, minPrice, null, null))
                .thenReturn(List.of(standardProduct, premiumProduct));

        // Act and Assert: Send a GET request with
        // the minimum price query parameter.
        mockMvc.perform(get("/products")
                        .param("minPrice", minPrice.toPlainString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("Standard Game"))
                .andExpect(jsonPath("$[0].price").value(40.00))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].featured").value(false))
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].name")
                        .value("Premium Game"))
                .andExpect(jsonPath("$[1].price").value(59.99))
                .andExpect(jsonPath("$[1].categoryId").value(2))
                .andExpect(jsonPath("$[1].featured").value(true));

        // Verify that the controller passed the minimum
        // price and left all other filters as null.
        verify(productService, times(1))
                .search(null, minPrice, null, null);

        // Verify that no unexpected service calls occurred.
        verifyNoMoreInteractions(productService);
    }
    @Test
    void search_whenMaxPriceProvided_shouldReturnMatchingProductsAndStatus200() throws Exception
    {   // Arrange: Set the maximum price filter.
        BigDecimal maxPrice = new BigDecimal("40.00");

        // Create a featured product priced below
        // the maximum price.
        Product budgetProduct = new Product();
        budgetProduct.setProductId(1);
        budgetProduct.setName("Budget Game");
        budgetProduct.setPrice(new BigDecimal("29.99"));
        budgetProduct.setCategoryId(1);
        budgetProduct.setSubCategory("Adventure");
        budgetProduct.setFeatured(true);

        // Create a non-featured product priced exactly
        // at the maximum price.
        Product standardProduct = new Product();
        standardProduct.setProductId(2);
        standardProduct.setName("Standard Game");
        standardProduct.setPrice(new BigDecimal("40.00"));
        standardProduct.setCategoryId(2);
        standardProduct.setSubCategory("Action");
        standardProduct.setFeatured(false);

        // Mock the service to return products priced
        // at or below the maximum price.
        when(productService.search(null, null, maxPrice, null))
                .thenReturn(List.of(budgetProduct, standardProduct));

        // Act and Assert: Send a GET request with
        // the maximum price query parameter.
        mockMvc.perform(get("/products")
                        .param("maxPrice", maxPrice.toPlainString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("Budget Game"))
                .andExpect(jsonPath("$[0].price").value(29.99))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].featured").value(true))
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].name")
                        .value("Standard Game"))
                .andExpect(jsonPath("$[1].price").value(40.00))
                .andExpect(jsonPath("$[1].categoryId").value(2))
                .andExpect(jsonPath("$[1].featured").value(false));

        // Verify that the controller passed the maximum
        // price and left all other filters as null.
        verify(productService, times(1)).search(
                null, null, maxPrice, null
        );
        // Verify that no unexpected service calls occurred.
        verifyNoMoreInteractions(productService);
    }
    @Test
    void search_whenSubCategoryProvided_shouldReturnMatchingProductsAndStatus200() throws Exception
    {   // Arrange: Set the selected subcategory.
        String subCategory = "Adventure";

        // Create a featured product with a matching subcategory.
        Product adventureProduct = new Product();
        adventureProduct.setProductId(1);
        adventureProduct.setName("Adventure Game");
        adventureProduct.setPrice(new BigDecimal("59.99"));
        adventureProduct.setCategoryId(1);
        adventureProduct.setSubCategory("Adventure");
        adventureProduct.setFeatured(true);

        // Create a non-featured product with a lowercase matching subcategory.
        Product openWorldProduct = new Product();
        openWorldProduct.setProductId(2);
        openWorldProduct.setName("Open World Game");
        openWorldProduct.setPrice(new BigDecimal("39.99"));
        openWorldProduct.setCategoryId(2);
        openWorldProduct.setSubCategory("adventure");
        openWorldProduct.setFeatured(false);

        // Create a non-featured product with an uppercase matching subcategory.
        Product fantasyProduct = new Product();
        fantasyProduct.setProductId(3);
        fantasyProduct.setName("Fantasy Game");
        fantasyProduct.setPrice(new BigDecimal("49.99"));
        fantasyProduct.setCategoryId(1);
        fantasyProduct.setSubCategory("ADVENTURE");
        fantasyProduct.setFeatured(false);

        // Mock the service to return products matching the requested subcategory.
        when(productService.search(null, null, null, subCategory))
                .thenReturn(List.of(adventureProduct, openWorldProduct, fantasyProduct));

        // Act and Assert: Send a GET request with the subcategory query parameter.
        mockMvc.perform(get("/products")
                        .param("subCategory", subCategory))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("Adventure Game"))
                .andExpect(jsonPath("$[0].price").value(59.99))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].subCategory")
                        .value("Adventure"))
                .andExpect(jsonPath("$[0].featured").value(true))
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].name")
                        .value("Open World Game"))
                .andExpect(jsonPath("$[1].price").value(39.99))
                .andExpect(jsonPath("$[1].categoryId").value(2))
                .andExpect(jsonPath("$[1].subCategory")
                        .value("adventure"))
                .andExpect(jsonPath("$[1].featured").value(false))
                .andExpect(jsonPath("$[2].productId").value(3))
                .andExpect(jsonPath("$[2].name")
                        .value("Fantasy Game"))
                .andExpect(jsonPath("$[2].price").value(49.99))
                .andExpect(jsonPath("$[2].categoryId").value(1))
                .andExpect(jsonPath("$[2].subCategory")
                        .value("ADVENTURE"))
                .andExpect(jsonPath("$[2].featured").value(false));
        // Verifying that the controller passed the subcategory
        // and left all other search filters as null.
        verify(productService, times(1)).search(
                null, null, null, subCategory
        );
        // Verifying that no unexpected service calls occurred.
        verifyNoMoreInteractions(productService);
    }
    @Test
    void search_whenAllFiltersProvided_shouldReturnMatchingProductsAndStatus200() throws Exception
    {   // Arrange: Set all four search filters.
        int categoryId = 1;
        BigDecimal minPrice = new BigDecimal("30.00");
        BigDecimal maxPrice = new BigDecimal("60.00");
        String subCategory = "Adventure";

        // Create a featured product that matches all four search filters.
        Product adventureProduct = new Product();
        adventureProduct.setProductId(1);
        adventureProduct.setName("Adventure Game");
        adventureProduct.setPrice(new BigDecimal("49.99"));
        adventureProduct.setCategoryId(categoryId);
        adventureProduct.setSubCategory("Adventure");
        adventureProduct.setFeatured(true);

        // Create a non-featured product that also matches all four search filters.
        Product fantasyProduct = new Product();
        fantasyProduct.setProductId(2);
        fantasyProduct.setName("Fantasy Game");
        fantasyProduct.setPrice(new BigDecimal("39.99"));
        fantasyProduct.setCategoryId(categoryId);
        fantasyProduct.setSubCategory("adventure");
        fantasyProduct.setFeatured(false);

        // Mock the service to return products matching all four search filters.
        when(productService.search(
                categoryId,
                minPrice,
                maxPrice,
                subCategory))
                .thenReturn(List.of(adventureProduct, fantasyProduct));

        // Act and Assert: Send a GET request containing all four search query parameters.
        mockMvc.perform(get("/products")
                        .param("cat", String.valueOf(categoryId))
                        .param("minPrice", minPrice.toPlainString())
                        .param("maxPrice", maxPrice.toPlainString())
                        .param("subCategory", subCategory))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("Adventure Game"))
                .andExpect(jsonPath("$[0].price").value(49.99))
                .andExpect(jsonPath("$[0].categoryId")
                        .value(categoryId))
                .andExpect(jsonPath("$[0].subCategory")
                        .value("Adventure"))
                .andExpect(jsonPath("$[0].featured").value(true))
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].name")
                        .value("Fantasy Game"))
                .andExpect(jsonPath("$[1].price").value(39.99))
                .andExpect(jsonPath("$[1].categoryId")
                        .value(categoryId))
                .andExpect(jsonPath("$[1].subCategory")
                        .value("adventure"))
                .andExpect(jsonPath("$[1].featured").value(false));

        // Verifying that the controller passed all four search filters in the correct argument order.
        verify(productService, times(1))
                .search(categoryId, minPrice, maxPrice, subCategory);

        // Verifying that no unexpected service calls occurred.
        verifyNoMoreInteractions(productService);
    }
    @Test
    void search_whenNoProductsMatch_shouldReturnEmptyArrayAndStatus200() throws Exception
    {   // Arrange: Set a maximum price that will
        // produce no matching products.
        BigDecimal maxPrice = new BigDecimal("10.00");

        // Mock the service to return an empty list
        // when no products match the search filters.
        when(productService.search(null, null, maxPrice, null))
                .thenReturn(List.of());

        // Act and Assert: Send a GET request with
        // the maximum price query parameter.
        mockMvc.perform(get("/products")
                        .param("maxPrice", maxPrice.toPlainString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0))
                .andExpect(content().json("[]"));

        // Verify that the controller passed the maximum
        // price and left all other search filters as null.
        verify(productService, times(1))
                .search(null, null, maxPrice, null);

        // Verify that no unexpected service calls occurred.
        verifyNoMoreInteractions(productService);
    }
}