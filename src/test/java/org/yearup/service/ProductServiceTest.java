package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest
{
    // Mock the repository so the tests do not use
    // the actual MySQL database.
    @Mock
    private org.yearup.repository.CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    // Inject the mocked repository into ProductService.
    @InjectMocks
    private ProductService productService;

    @Test
    void search_whenNoFilters_shouldReturnAllProducts()
    {
        // Arrange: Create a featured product.
        Product featuredProduct = new Product();
        featuredProduct.setProductId(1);
        featuredProduct.setName("Featured Console Game");
        featuredProduct.setPrice(new BigDecimal("59.99"));
        featuredProduct.setCategoryId(1);
        featuredProduct.setSubCategory("Adventure");
        featuredProduct.setFeatured(true);

        // Arrange: Create a non-featured product.
        Product nonFeaturedProduct = new Product();
        nonFeaturedProduct.setProductId(2);
        nonFeaturedProduct.setName("Non-Featured PC Game");
        nonFeaturedProduct.setPrice(new BigDecimal("39.99"));
        nonFeaturedProduct.setCategoryId(2);
        nonFeaturedProduct.setSubCategory("Action");
        nonFeaturedProduct.setFeatured(false);

        // Mock the repository to return both products.
        when(productRepository.findAll())
                .thenReturn(List.of(
                        featuredProduct,
                        nonFeaturedProduct
                ));

        // Act: Search without applying any filters.
        List<Product> result =
                productService.search(null, null, null, null);

        // Assert: Both products should be returned,
        // regardless of their featured status.
        assertNotNull(result);
        assertEquals(2, result.size());

        assertTrue(result.contains(featuredProduct));
        assertTrue(result.contains(nonFeaturedProduct));

        // Verify that all products were retrieved once.
        verify(productRepository, times(1)).findAll();

        // Verify that no category filter was applied.
        verify(productRepository, never())
                .findByCategoryId(anyInt());
    }
    @Test
    void search_whenCategoryProvided_shouldReturnProductsFromCategory()
    {   // Arrange: Select the Console Games category.
        int categoryId = 1;

        // Create a featured console game.
        Product featuredProduct = new Product();
        featuredProduct.setProductId(1);
        featuredProduct.setName("Featured Console Game");
        featuredProduct.setPrice(new BigDecimal("59.99"));
        featuredProduct.setCategoryId(categoryId);
        featuredProduct.setFeatured(true);

        // Create a non-featured console game.
        Product nonFeaturedProduct = new Product();
        nonFeaturedProduct.setProductId(2);
        nonFeaturedProduct.setName("Non-Featured Console Game");
        nonFeaturedProduct.setPrice(new BigDecimal("39.99"));
        nonFeaturedProduct.setCategoryId(categoryId);
        nonFeaturedProduct.setFeatured(false);

        // Mock the repository to return products
        // belonging to the selected category.
        when(productRepository.findByCategoryId(categoryId))
                .thenReturn(List.of(
                        featuredProduct,
                        nonFeaturedProduct
                ));

        // Act: Search using only the category filter.
        List<Product> result =
                productService.search(categoryId, null, null, null);

        // Assert: Both products should be returned.
        assertNotNull(result);
        assertEquals(2, result.size());

        assertTrue(result.contains(featuredProduct));
        assertTrue(result.contains(nonFeaturedProduct));

        // Verify that every returned product belongs
        // to the requested category.
        assertTrue(result.stream()
                .allMatch(product ->
                        product.getCategoryId() == categoryId));

        // Verify that the correct repository method was called.
        verify(productRepository, times(1))
                .findByCategoryId(categoryId);

        // Verify that retrieving all products was unnecessary.
        verify(productRepository, never()).findAll();
    }
    @Test
    void search_whenMinPriceProvided_shouldReturnProductsAtOrAboveMinPrice()
    {   // Arrange: Set the minimum search price.
        BigDecimal minPrice = new BigDecimal("40.00");

        // Create a product below the minimum price.
        Product budgetProduct = new Product();
        budgetProduct.setProductId(1);
        budgetProduct.setName("Budget Game");
        budgetProduct.setPrice(new BigDecimal("29.99"));
        budgetProduct.setFeatured(true);

        // Create a non-featured product equal to the minimum price.
        Product standardProduct = new Product();
        standardProduct.setProductId(2);
        standardProduct.setName("Standard Game");
        standardProduct.setPrice(new BigDecimal("40.00"));
        standardProduct.setFeatured(false);

        // Create a product above the minimum price.
        Product premiumProduct = new Product();
        premiumProduct.setProductId(3);
        premiumProduct.setName("Premium Game");
        premiumProduct.setPrice(new BigDecimal("59.99"));
        premiumProduct.setFeatured(true);

        // Mock the repository to return all three products.
        when(productRepository.findAll())
                .thenReturn(List.of(budgetProduct, standardProduct, premiumProduct));

        // Act: Search using only the minimum price filter.
        List<Product> result = productService.search(null, minPrice,
                null, null);

        // Assert: Only two products should match the minimum price.
        assertNotNull(result);
        assertEquals(2, result.size());

        // Verify that products at or above the minimum are included.
        assertTrue(result.contains(standardProduct));
        assertTrue(result.contains(premiumProduct));

        // Verify that the product below the minimum is excluded.
        assertFalse(result.contains(budgetProduct));

        // Verify that every returned product meets the minimum price.
        assertTrue(result.stream().allMatch(product ->
                        product.getPrice().compareTo(minPrice) >= 0));

        // Verify that all products were retrieved once.
        verify(productRepository, times(1)).findAll();

        // Verify that no category filter was applied.
        verify(productRepository, never())
                .findByCategoryId(anyInt());
    }
    @Test
    void search_whenMaxPriceProvided_shouldReturnProductsAtOrBelowMaxPrice()
    {   // Arrange: Set the maximum search price.
        BigDecimal maxPrice = new BigDecimal("40.00");

        // Create a product below the maximum price.
        Product budgetProduct = new Product();
        budgetProduct.setProductId(1);
        budgetProduct.setName("Budget Game");
        budgetProduct.setPrice(new BigDecimal("29.99"));
        budgetProduct.setFeatured(true);

        // Create a non-featured product equal to the maximum price.
        Product standardProduct = new Product();
        standardProduct.setProductId(2);
        standardProduct.setName("Standard Game");
        standardProduct.setPrice(new BigDecimal("40.00"));
        standardProduct.setFeatured(false);

        // Create a product above the maximum price.
        Product premiumProduct = new Product();
        premiumProduct.setProductId(3);
        premiumProduct.setName("Premium Game");
        premiumProduct.setPrice(new BigDecimal("59.99"));
        premiumProduct.setFeatured(true);

        // Mock the repository to return all three products.
        when(productRepository.findAll()).thenReturn(List.of(
                        budgetProduct,
                        standardProduct,
                        premiumProduct));

        // Act: Search using only the maximum price filter.
        List<Product> result = productService.search(
                null, null, maxPrice, null);

        // Assert: Only two products should match the maximum price.
        assertNotNull(result);
        assertEquals(2, result.size());

        // Verify that products at or below the maximum are included.
        assertTrue(result.contains(budgetProduct));
        assertTrue(result.contains(standardProduct));

        // Verify that the product above the maximum is excluded.
        assertFalse(result.contains(premiumProduct));

        // Verify that every returned product meets the maximum price.
        assertTrue(result.stream().allMatch(product ->
                        product.getPrice().compareTo(maxPrice) <= 0));

        // Verify that all products were retrieved once.
        verify(productRepository, times(1)).findAll();

        // Verify that no category filter was applied.
        verify(productRepository, never()).findByCategoryId(anyInt());
    }
    @Test
    void search_whenPriceRangeProvided_shouldIncludeBothPriceBoundaries()
    {   // Arrange: Set the minimum and maximum search prices.
        BigDecimal minPrice = new BigDecimal("30.00");
        BigDecimal maxPrice = new BigDecimal("60.00");

        // Create a product one cent below the minimum price.
        Product belowMinimum = new Product();
        belowMinimum.setProductId(1);
        belowMinimum.setName("Budget Game");
        belowMinimum.setPrice(new BigDecimal("29.99"));
        belowMinimum.setFeatured(true);

        // Create a non-featured product at the minimum price.
        Product atMinimum = new Product();
        atMinimum.setProductId(2);
        atMinimum.setName("Minimum Price Game");
        atMinimum.setPrice(new BigDecimal("30.00"));
        atMinimum.setFeatured(false);

        // Create a product within the price range.
        Product withinRange = new Product();
        withinRange.setProductId(3);
        withinRange.setName("Standard Game");
        withinRange.setPrice(new BigDecimal("45.00"));
        withinRange.setFeatured(true);

        // Create a non-featured product at the maximum price.
        Product atMaximum = new Product();
        atMaximum.setProductId(4);
        atMaximum.setName("Maximum Price Game");
        atMaximum.setPrice(new BigDecimal("60.00"));
        atMaximum.setFeatured(false);

        // Create a product one cent above the maximum price.
        Product aboveMaximum = new Product();
        aboveMaximum.setProductId(5);
        aboveMaximum.setName("Premium Game");
        aboveMaximum.setPrice(new BigDecimal("60.01"));
        aboveMaximum.setFeatured(true);

        // Mock the repository to return all five products.
        when(productRepository.findAll()).thenReturn(List.of(
                        belowMinimum,
                        atMinimum,
                        withinRange,
                        atMaximum,
                        aboveMaximum));

        // Act: Search using both price filters.
        List<Product> result = productService.search(
                        null, minPrice, maxPrice, null);

        // Assert: Exactly three products should match.
        assertNotNull(result);
        assertEquals(3, result.size());

        // Verify that both price boundaries are included.
        assertTrue(result.contains(atMinimum));
        assertTrue(result.contains(atMaximum));

        // Verify that products within the range are included.
        assertTrue(result.contains(withinRange));

        // Verify that products outside the range are excluded.
        assertFalse(result.contains(belowMinimum));
        assertFalse(result.contains(aboveMaximum));

        // Verify that every returned product satisfies
        // both the minimum and maximum price conditions.
        assertTrue(result.stream().allMatch(product ->
                        product.getPrice().compareTo(minPrice) >= 0
                                && product.getPrice().compareTo(maxPrice) <= 0));

        // Verify that all products were retrieved once.
        verify(productRepository, times(1)).findAll();

        // Verify that no category filter was applied.
        verify(productRepository, never()).findByCategoryId(anyInt());
    }
    @Test
    void search_whenSubCategoryProvided_shouldMatchIgnoringCase()
    {   // Arrange: Set the requested subcategory.
        String subCategory = "Adventure";

        // Create a featured product with matching capitalization.
        Product adventureProduct = new Product();
        adventureProduct.setProductId(1);
        adventureProduct.setName("Adventure Game");
        adventureProduct.setPrice(new BigDecimal("59.99"));
        adventureProduct.setSubCategory("Adventure");
        adventureProduct.setFeatured(true);

        // Create a non-featured product with lowercase subcategory.
        Product openWorldProduct = new Product();
        openWorldProduct.setProductId(2);
        openWorldProduct.setName("Open World Game");
        openWorldProduct.setPrice(new BigDecimal("39.99"));
        openWorldProduct.setSubCategory("adventure");
        openWorldProduct.setFeatured(false);

        // Create a non-featured product with uppercase subcategory.
        Product fantasyProduct = new Product();
        fantasyProduct.setProductId(3);
        fantasyProduct.setName("Fantasy Game");
        fantasyProduct.setPrice(new BigDecimal("49.99"));
        fantasyProduct.setSubCategory("ADVENTURE");
        fantasyProduct.setFeatured(false);

        // Create a featured product with a different subcategory.
        Product racingProduct = new Product();
        racingProduct.setProductId(4);
        racingProduct.setName("Racing Game");
        racingProduct.setPrice(new BigDecimal("29.99"));
        racingProduct.setSubCategory("Racing");
        racingProduct.setFeatured(true);

        // Create a non-featured product with a different subcategory.
        Product strategyProduct = new Product();
        strategyProduct.setProductId(5);
        strategyProduct.setName("Strategy Game");
        strategyProduct.setPrice(new BigDecimal("19.99"));
        strategyProduct.setSubCategory("Strategy");
        strategyProduct.setFeatured(false);

        // Mock the repository to return all five products.
        when(productRepository.findAll()).thenReturn(List.of(
                        adventureProduct,
                        openWorldProduct,
                        fantasyProduct,
                        racingProduct,
                        strategyProduct));

        // Act: Search using only the subcategory filter.
        List<Product> result = productService.search(null, null,
                null, subCategory);

        // Assert: Exactly three products should match.
        assertNotNull(result);
        assertEquals(3, result.size());

        // Verify that matching products are included
        // regardless of capitalization or featured status.
        assertTrue(result.contains(adventureProduct));
        assertTrue(result.contains(openWorldProduct));
        assertTrue(result.contains(fantasyProduct));

        // Verify that unrelated subcategories are excluded.
        assertFalse(result.contains(racingProduct));
        assertFalse(result.contains(strategyProduct));

        // Verify that every returned product matches
        // the requested subcategory without case sensitivity.
        assertTrue(result.stream().allMatch(product ->
                        subCategory.equalsIgnoreCase(product.getSubCategory())));

        // Verify that all products were retrieved once.
        verify(productRepository, times(1)).findAll();

        // Verify that no category filter was applied.
        verify(productRepository, never()).findByCategoryId(anyInt());
    }
    @Test
    void search_whenAllFiltersProvided_shouldReturnOnlyMatchingProducts()
    {   // Arrange: Set all four search filters.
        int categoryId = 1;
        BigDecimal minPrice = new BigDecimal("30.00");
        BigDecimal maxPrice = new BigDecimal("60.00");
        String subCategory = "Adventure";

        // Create a featured product matching all filters.
        Product adventureProduct = new Product();
        adventureProduct.setProductId(1);
        adventureProduct.setName("Adventure Game");
        adventureProduct.setCategoryId(categoryId);
        adventureProduct.setPrice(new BigDecimal("49.99"));
        adventureProduct.setSubCategory("Adventure");
        adventureProduct.setFeatured(true);

        // Create a non-featured product matching all filters.
        Product fantasyProduct = new Product();
        fantasyProduct.setProductId(2);
        fantasyProduct.setName("Fantasy Game");
        fantasyProduct.setCategoryId(categoryId);
        fantasyProduct.setPrice(new BigDecimal("39.99"));
        fantasyProduct.setSubCategory("adventure");
        fantasyProduct.setFeatured(false);

        // Create a product below the minimum price.
        Product budgetProduct = new Product();
        budgetProduct.setProductId(3);
        budgetProduct.setName("Budget Game");
        budgetProduct.setCategoryId(categoryId);
        budgetProduct.setPrice(new BigDecimal("19.99"));
        budgetProduct.setSubCategory("Adventure");
        budgetProduct.setFeatured(true);

        // Create a product above the maximum price.
        Product premiumProduct = new Product();
        premiumProduct.setProductId(4);
        premiumProduct.setName("Premium Game");
        premiumProduct.setCategoryId(categoryId);
        premiumProduct.setPrice(new BigDecimal("69.99"));
        premiumProduct.setSubCategory("Adventure");
        premiumProduct.setFeatured(false);

        // Create a product with a different subcategory.
        Product racingProduct = new Product();
        racingProduct.setProductId(5);
        racingProduct.setName("Racing Game");
        racingProduct.setCategoryId(categoryId);
        racingProduct.setPrice(new BigDecimal("49.99"));
        racingProduct.setSubCategory("Racing");
        racingProduct.setFeatured(true);

        // Mock the repository to return only products
        // belonging to the selected category.
        when(productRepository.findByCategoryId(categoryId)).thenReturn(List.of(
                        adventureProduct,
                        fantasyProduct,
                        budgetProduct,
                        premiumProduct,
                        racingProduct));

        // Act: Search using all four filters simultaneously.
        List<Product> result = productService.search(
                        categoryId,
                        minPrice,
                        maxPrice,
                        subCategory);

        // Assert: Exactly two products should match.
        assertNotNull(result);
        assertEquals(2, result.size());

        // Verify that both matching products are included,
        // regardless of their featured status.
        assertTrue(result.contains(adventureProduct));
        assertTrue(result.contains(fantasyProduct));

        // Verify that products failing any filter are excluded.
        assertFalse(result.contains(budgetProduct));
        assertFalse(result.contains(premiumProduct));
        assertFalse(result.contains(racingProduct));

        // Verify that every returned product satisfies
        // all four search conditions.
        assertTrue(result.stream().allMatch(product -> product.getCategoryId() == categoryId
                && product.getPrice().compareTo(minPrice) >= 0
                && product.getPrice().compareTo(maxPrice) <= 0
                && subCategory.equalsIgnoreCase(
                        product.getSubCategory())));

        // Verify that the correct category was retrieved.
        verify(productRepository, times(1)).findByCategoryId(categoryId);

        // Verify that retrieving all products was unnecessary.
        verify(productRepository, never()).findAll();
    }
    @Test
    void search_whenNoProductsMatch_shouldReturnEmptyList()
    {   // Arrange: Set a maximum price that no products satisfy.
        BigDecimal maxPrice = new BigDecimal("10.00");

        // Create a featured product above the maximum price.
        Product budgetProduct = new Product();
        budgetProduct.setProductId(1);
        budgetProduct.setName("Budget Game");
        budgetProduct.setPrice(new BigDecimal("19.99"));
        budgetProduct.setFeatured(true);

        // Create a non-featured product above the maximum price.
        Product standardProduct = new Product();
        standardProduct.setProductId(2);
        standardProduct.setName("Standard Game");
        standardProduct.setPrice(new BigDecimal("39.99"));
        standardProduct.setFeatured(false);

        // Create another featured product above the maximum price.
        Product premiumProduct = new Product();
        premiumProduct.setProductId(3);
        premiumProduct.setName("Premium Game");
        premiumProduct.setPrice(new BigDecimal("59.99"));
        premiumProduct.setFeatured(true);

        // Mock the repository to return all three products.
        when(productRepository.findAll()).thenReturn(List.of(
                        budgetProduct,
                        standardProduct,
                        premiumProduct));

        // Act: Search for products costing $10.00 or less.
        List<Product> result = productService.search(null, null,
                maxPrice, null);

        // Assert: The result should never be null.
        assertNotNull(result);

        // Verify that no products match the search criteria.
        assertTrue(result.isEmpty());

        // Verify that all products were retrieved once.
        verify(productRepository, times(1)).findAll();

        // Verify that no category filter was applied.
        verify(productRepository, never()).findByCategoryId(anyInt());
    }
    @Test
    void search_whenInventoryIsEmpty_shouldReturnEmptyList()
    {   // Arrange: Mock the repository to return an empty inventory.
        when(productRepository.findAll()).thenReturn(List.of());

        // Act: Search without applying any filters.
        List<Product> result = productService.search(null, null,
                null, null);

        // Assert: The result should never be null.
        assertNotNull(result);

        // Verify that an empty inventory returns an empty list.
        assertTrue(result.isEmpty());

        // Verify that all products were retrieved once.
        verify(productRepository, times(1)).findAll();

        // Verify that no category filter was applied.
        verify(productRepository, never()).findByCategoryId(anyInt());
    }
    @Test
    void update_whenStockChanges_shouldSaveUpdatedStock()
    {   // Arrange: Create the original product stored in the database.
        Product existingProduct = new Product(
                1,
                "The Legend of Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "An open-world adventure game.",
                "Adventure",
                50,
                true,
                "zelda.jpg"
        );

        // Create an updated product with a different stock quantity.
        Product updatedProduct = new Product(
                1,
                "The Legend of Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "An open-world adventure game.",
                "Adventure",
                75,
                true,
                "zelda.jpg"
        );

        // Mock the repository finding the original product.
        when(productRepository.findByIdForUpdate(1)).thenReturn(Optional.of(existingProduct));
        when(categoryRepository.existsById(1)).thenReturn(true);

        // Mock the repository saving the modified product.
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);

        // Act: Update the product through the service.
        Product result = productService.update(1, updatedProduct);

        // Assert: Verify that the updated stock was saved.
        assertEquals(75, result.getStock());
        assertEquals(75, existingProduct.getStock());

        // Verify that the repository retrieved and saved the product.
        verify(productRepository, times(1)).findByIdForUpdate(1);
        verify(productRepository, times(1)).save(existingProduct);
    }

    @Test
    void search_whenPriceRangeReversed_shouldReject() {
        var error = assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> productService.search(null, new BigDecimal("20"), new BigDecimal("10"), null));
        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(productRepository);
    }

    @Test
    void create_whenNegativePrice_shouldRejectBeforeSaving() {
        Product product = new Product();
        product.setName("QA product");
        product.setPrice(new BigDecimal("-1.00"));
        product.setCategoryId(1);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> productService.create(product));
        verifyNoInteractions(productRepository);
    }

    @Test
    void create_whenCategoryMissing_shouldReject() {
        Product product = new Product();
        product.setName("QA product");
        product.setPrice(new BigDecimal("1.00"));
        product.setCategoryId(99999);
        when(categoryRepository.existsById(99999)).thenReturn(false);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> productService.create(product));
        verifyNoInteractions(productRepository);
    }
}
