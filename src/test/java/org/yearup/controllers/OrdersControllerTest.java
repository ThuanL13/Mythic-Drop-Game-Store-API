package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrdersControllerTest {
    // Mock the services used by OrdersController.
    @Mock
    private OrderService orderService;

    @Mock
    private UserService userService;

    // Inject the mocked services into the controller.
    @InjectMocks
    private OrdersController ordersController;

    private MockMvc mockMvc;

    // Configure MockMvc before each controller test.
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ordersController).build();
    }

    // Creates a mock authenticated customer.
    private void mockAuthenticatedUser(String username, int userId) {
        User user = mock(User.class);

        when(user.getId()).thenReturn(userId);

        when(userService.getByUserName(username)).thenReturn(user);
    }

    // Creates an example saved order for successful tests.
    private Order createOrder(int orderId, int userId, String address) {
        Order order = new Order();
        order.setOrderId(orderId);
        order.setUserId(userId);

        order.setDate(LocalDateTime.of(2026, 12, 28, 15, 30, 0));

        order.setAddress(address);
        order.setCity("Dallas");
        order.setState("TX");
        order.setZip("75051");

        order.setShippingAmount(new BigDecimal("0.00"));
        return order;
    }
    @Test
    void checkout_whenSuccessful_shouldReturnCreated() throws Exception {
        // Arrange
        int userId = 1;
        Principal principal = () -> "user";

        mockAuthenticatedUser("user", userId);

        Order order = createOrder(100, userId, "789 Oak Avenue");

        when(orderService.checkout(userId)).thenReturn(order);

        // Act and Assert
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(100))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.date").exists())
                .andExpect(jsonPath("$.address").value("789 Oak Avenue"))
                .andExpect(jsonPath("$.city").value("Dallas"))
                .andExpect(jsonPath("$.state").value("TX"))
                .andExpect(jsonPath("$.zip").value("75051"))
                .andExpect(jsonPath("$.shippingAmount").value(0.0));

        // Verify the authenticated customer's identity.
        verify(userService, times(1)).getByUserName("user");

        verify(orderService, times(1)).checkout(userId);

        verifyNoMoreInteractions(orderService);
    }
    @Test
    void checkout_whenGeorgeIsAuthenticated_shouldUseGeorgeId() throws Exception {
        // Arrange
        int userId = 3;
        Principal principal = () -> "george";

        mockAuthenticatedUser("george", userId);

        Order order = createOrder(101, userId, "123 Birch Parkway");

        when(orderService.checkout(userId)).thenReturn(order);

        // Act and Assert
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(101))
                .andExpect(jsonPath("$.userId").value(3))
                .andExpect(jsonPath("$.address").value("123 Birch Parkway"));

        verify(userService, times(1)).getByUserName("george");

        verify(orderService, times(1)).checkout(3);

        // Verify checkout was not performed for another user.
        verify(orderService, never()).checkout(1);
        verify(orderService, never()).checkout(2);
        verifyNoMoreInteractions(orderService);
    }
    @Test
    void checkout_whenCartIsEmpty_shouldReturnBadRequest() throws Exception {
        // Arrange
        int userId = 1;

        Principal principal = () -> "user";

        mockAuthenticatedUser("user", userId);

        when(orderService.checkout(userId)).thenThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Shopping cart is empty"));

        // Act and Assert
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isBadRequest());
        verify(userService, times(1))
                .getByUserName("user");
        verify(orderService, times(1))
                .checkout(userId);
    }
    @Test
    void checkout_whenStockIsInsufficient_shouldReturnBadRequest() throws Exception {
        // Arrange
        int userId = 1;

        Principal principal = () -> "user";
        mockAuthenticatedUser("user", userId);
        when(orderService.checkout(userId)).thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock"));
        // Act and Assert
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isBadRequest());
        verify(userService, times(1))
                .getByUserName("user");
        verify(orderService, times(1)).checkout(userId);
    }
    @Test
    void checkout_whenShippingIsIncomplete_shouldReturnBadRequest() throws Exception {
        // Arrange
        int userId = 1;

        Principal principal = () -> "user";

        mockAuthenticatedUser("user", userId);

        when(orderService.checkout(userId)).thenThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Address is required for checkout"));

        // Act and Assert
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isBadRequest());
        verify(userService, times(1))
                .getByUserName("user");
        verify(orderService, times(1)).checkout(userId);
    }
    @Test
    void checkout_whenProductDoesNotExist_shouldReturnNotFound() throws Exception {
        // Arrange
        int userId = 1;
        Principal principal = () -> "user";

        mockAuthenticatedUser("user", userId);

        when(orderService.checkout(userId)).thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found"));
        // Act and Assert
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isNotFound());
        verify(userService, times(1))
                .getByUserName("user");
        verify(orderService, times(1))
                .checkout(userId);
    }
}
