package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCartItem;

import java.math.BigDecimal;

import java.security.Principal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ShoppingCartControllerTest {
    // Mock the shopping cart service.
    @Mock
    private ShoppingCartService shoppingCartService;

    // Mock the user service.
    @Mock
    private UserService userService;

    // Inject the mocked services into the controller.
    @InjectMocks
    private ShoppingCartController shoppingCartController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Configure MockMvc to test the controller in isolation.
        mockMvc = MockMvcBuilders.standaloneSetup(shoppingCartController).build();
    }
    @Test
    void getCart_whenCartIsEmpty_shouldReturnEmptyCartAndStatus200() throws Exception
    {   // Arrange: Simulate an authenticated customer.
        Principal principal = () -> "user";

        // Mock the user returned by the user service.
        User user = mock(User.class);

        when(user.getId()).thenReturn(1);

        // Create an empty shopping cart.
        ShoppingCart shoppingCart = new ShoppingCart();

        // Mock the authenticated user's database lookup.
        when(userService.getByUserName("user")).thenReturn(user);

        // Mock the shopping cart belonging to this user.
        when(shoppingCartService.getByUserId(1)).thenReturn(shoppingCart);

        // Act and Assert: Send a GET request to the cart endpoint.
        mockMvc.perform(get("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isMap())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));

        // Verify that the authenticated username was used.
        verify(userService, times(1)).getByUserName("user");

        // Verify that only the correct user's cart was retrieved.
        verify(shoppingCartService, times(1)).getByUserId(1);

        // Verify that no unexpected service operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void getCart_whenCartHasItems_shouldReturnPopulatedCartAndStatus200() throws Exception
    {   // Arrange: Simulate George as the authenticated customer.
        Principal principal = () -> "george";

        // Mock George's user information.
        User user = mock(User.class);
        when(user.getId()).thenReturn(3);

        // Create the first product.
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
        // Create the second product.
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

        // Create the first shopping cart item.
        ShoppingCartItem firstItem = new ShoppingCartItem();
        firstItem.setProduct(firstProduct);
        firstItem.setQuantity(2);

        // Create the second shopping cart item.
        ShoppingCartItem secondItem = new ShoppingCartItem();
        secondItem.setProduct(secondProduct);
        secondItem.setQuantity(1);

        // Add both items to the shopping cart.
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.add(firstItem);
        shoppingCart.add(secondItem);

        // Mock the authenticated user's database lookup.
        when(userService.getByUserName("george")).thenReturn(user);

        // Mock the shopping cart belonging to George.
        when(shoppingCartService.getByUserId(3)).thenReturn(shoppingCart);

        // Act and Assert: Retrieve George's shopping cart.
        mockMvc.perform(get("/cart").principal(principal)).andExpect(status().isOk())
                // Verify that both distinct products are present.
                .andExpect(jsonPath("$.items").isMap())
                .andExpect(jsonPath("$.items.length()").value(2))

                // Verify the first product's details.
                .andExpect(jsonPath("$.items['8'].product.productId")
                        .value(8))
                .andExpect(jsonPath("$.items['8'].product.name")
                        .value("The Last of Us Part II"))
                .andExpect(jsonPath("$.items['8'].product.price")
                        .value(39.99))
                .andExpect(jsonPath("$.items['8'].quantity")
                        .value(2))
                .andExpect(jsonPath("$.items['8'].discountPercent")
                        .value(0))
                .andExpect(jsonPath("$.items['8'].lineTotal")
                        .value(79.98))

                // Verify the second product's details.
                .andExpect(jsonPath("$.items['10'].product.productId")
                        .value(10))
                .andExpect(jsonPath("$.items['10'].product.name")
                        .value("Gears 5"))
                .andExpect(jsonPath("$.items['10'].product.price")
                        .value(29.99))
                .andExpect(jsonPath("$.items['10'].quantity")
                        .value(1))
                .andExpect(jsonPath("$.items['10'].discountPercent")
                        .value(0))
                .andExpect(jsonPath("$.items['10'].lineTotal")
                        .value(29.99))
                // Verify the complete shopping cart total.
                .andExpect(jsonPath("$.total").value(109.97));

        // Verify that George's username was used.
        verify(userService, times(1)).getByUserName("george");

        // Verify that only George's shopping cart was requested.
        verify(shoppingCartService, times(1)).getByUserId(3);

        // Verify that no unexpected service operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
}