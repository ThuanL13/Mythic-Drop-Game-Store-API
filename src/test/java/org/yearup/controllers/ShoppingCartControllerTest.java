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
}