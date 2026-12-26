package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest
{   // Mock the repository so tests do not access MySQL.
    @Mock
    private ShoppingCartRepository shoppingCartRepository;

    // Mock the product service to control product information.
    @Mock
    private ProductService productService;

    // Inject the mocked dependencies into the service being tested.
    @InjectMocks
    private ShoppingCartService shoppingCartService;

    @Test
    void getByUserId_whenCartIsEmpty_shouldReturnEmptyCart()
    {   // Arrange: Create a user ID with no saved cart items.
        int userId = 1;

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of());

        // Act: Retrieve the user's shopping cart.
        ShoppingCart result = shoppingCartService.getByUserId(userId);

        // Assert: Verify that an empty cart was returned.
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotal());

        // Verify that only the correct user's cart was retrieved.
        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        // No product lookup should occur for an empty cart.
        verifyNoInteractions(productService);
    }
    @Test
    void getByUserId_whenCartHasItems_shouldReturnPopulatedCart()
    {   // Arrange: Identify the user whose cart will be retrieved.
        int userId = 3;

        // Create the first saved cart row.
        CartItem firstCartItem = new CartItem();
        firstCartItem.setCartItemId(1);
        firstCartItem.setUserId(userId);
        firstCartItem.setProductId(8);
        firstCartItem.setQuantity(2);

        // Create the second saved cart row.
        CartItem secondCartItem = new CartItem();
        secondCartItem.setCartItemId(2);
        secondCartItem.setUserId(userId);
        secondCartItem.setProductId(10);
        secondCartItem.setQuantity(1);

        // Create the full product details for the first item.
        Product firstProduct = new Product(
                8,
                "The Last of Us Part II",
                new BigDecimal("39.99"),
                1,
                "An action-adventure game.",
                "Action",
                20,
                false,
                "last-of-us.jpg"
        );

        // Create the full product details for the second item.
        Product secondProduct = new Product(
                10,
                "Gears 5",
                new BigDecimal("29.99"),
                1,
                "A third-person shooter game.",
                "Shooter",
                30,
                false,
                "gears-5.jpg"
        );

        // Mock the repository returning the user's saved cart rows.
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(firstCartItem, secondCartItem));

        // Mock the product service returning full product details.
        when(productService.getById(8)).thenReturn(firstProduct);

        when(productService.getById(10)).thenReturn(secondProduct);

        // Act: Retrieve the populated shopping cart.
        ShoppingCart result = shoppingCartService.getByUserId(userId);

        // Assert: Verify that the cart contains both products.
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.contains(8));
        assertTrue(result.contains(10));

        // Retrieve both shopping cart items.
        ShoppingCartItem firstItem = result.get(8);
        ShoppingCartItem secondItem = result.get(10);

        // Verify that the full product objects were preserved.
        assertSame(firstProduct, firstItem.getProduct());
        assertSame(secondProduct, secondItem.getProduct());

        // Verify that the saved quantities were preserved.
        assertEquals(2, firstItem.getQuantity());
        assertEquals(1, secondItem.getQuantity());

        // Verify that no discounts were applied by default.
        assertEquals(BigDecimal.ZERO, firstItem.getDiscountPercent());
        assertEquals(BigDecimal.ZERO, secondItem.getDiscountPercent());

        // Verify the individual line totals.
        assertEquals(new BigDecimal("79.98"), firstItem.getLineTotal());
        assertEquals(new BigDecimal("29.99"), secondItem.getLineTotal());

        // Verify the complete shopping cart total.
        assertEquals(new BigDecimal("109.97"), result.getTotal());

        // Verify that the correct user's cart was retrieved.
        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        // Verify that both products were retrieved exactly once.
        verify(productService, times(1)).getById(8);
        verify(productService, times(1)).getById(10);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
}