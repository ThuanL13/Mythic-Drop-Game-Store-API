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
}