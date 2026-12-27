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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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
    @Test
    void addProduct_whenProductIsValid_shouldReturnUpdatedCartAndStatus201() throws Exception
    {   // Arrange: Identify the authenticated customer.
        int userId = 1;
        int productId = 1;

        Principal principal = () -> "user";

        // Mock the authenticated customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(userId);

        // Create the product being added to the shopping cart.
        Product product = new Product(
                productId,
                "Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "An open-world adventure game.",
                "Adventure",
                50,
                true,
                "zelda.jpg"
        );

        // Create a detailed shopping cart item.
        ShoppingCartItem shoppingCartItem = new ShoppingCartItem();

        shoppingCartItem.setProduct(product);
        shoppingCartItem.setQuantity(1);
        shoppingCartItem.setDiscountPercent(BigDecimal.ZERO);

        // Create the updated shopping cart.
        ShoppingCart shoppingCart = new ShoppingCart();

        shoppingCart.add(shoppingCartItem);

        // Mock retrieval of the authenticated customer.
        when(userService.getByUserName("user")).thenReturn(user);

        // Mock the service returning the updated shopping cart.
        when(shoppingCartService.addProduct(userId, productId)).thenReturn(shoppingCart);

        // Act and Assert: Send the POST request.
        mockMvc.perform(post("/cart/products/{productId}", productId).principal(principal))
                // Verify HTTP 201 Created.
                .andExpect(status().isCreated())
                // Verify the shopping cart contains one product.
                .andExpect(jsonPath("$.items").isMap())
                .andExpect(jsonPath("$.items.length()").value(1))

                // Verify the returned product details.
                .andExpect(jsonPath("$.items['1'].product.productId")
                        .value(1))
                .andExpect(jsonPath("$.items['1'].product.name")
                        .value("Zelda: Breath of the Wild"))
                .andExpect(jsonPath("$.items['1'].product.price")
                        .value(59.99))

                // Verify quantity and discount.
                .andExpect(jsonPath("$.items['1'].quantity")
                        .value(1))
                .andExpect(jsonPath("$.items['1'].discountPercent")
                        .value(0))

                // Verify the calculated shopping cart totals.
                .andExpect(jsonPath("$.items['1'].lineTotal")
                        .value(59.99))
                .andExpect(jsonPath("$.total")
                        .value(59.99));

        // Verify that the authenticated customer was retrieved.
        verify(userService, times(1)).getByUserName("user");

        // Verify that the correct user and product IDs were submitted.
        verify(shoppingCartService, times(1)).addProduct(userId, productId);

        // Verify that no unexpected service operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void addProduct_whenProductDoesNotExist_shouldReturnStatus404() throws Exception
    {   // Arrange: Identify the authenticated customer.
        int userId = 1;
        int productId = 99999;

        Principal principal = () -> "user";

        // Mock the authenticated customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(userId);

        // Mock retrieval of the authenticated customer.
        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate the service rejecting a nonexistent product.
        when(shoppingCartService.addProduct(userId, productId)).thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        // Act and Assert: Verify HTTP 404 Not Found.
        mockMvc.perform(post("/cart/products/{productId}", productId).principal(principal))
                .andExpect(status().isNotFound());

        // Verify that the authenticated customer was retrieved.
        verify(userService, times(1)).getByUserName("user");

        // Verify that the correct IDs were submitted to the service.
        verify(shoppingCartService, times(1)).addProduct(userId, productId);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void addProduct_whenStockIsInsufficient_shouldReturnStatus400() throws Exception
    {   // Arrange: Identify the authenticated customer.
        int userId = 1;
        int productId = 1;

        Principal principal = () -> "user";

        // Mock the authenticated customer.
        User user = mock(User.class);

        when(user.getId()).thenReturn(userId);

        // Mock retrieval of the authenticated customer.
        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate the service rejecting insufficient stock.
        when(shoppingCartService.addProduct(userId, productId)).thenThrow(new ResponseStatusException
                (
                        HttpStatus.BAD_REQUEST,
                        "Insufficient product stock"
                ));

        // Act and Assert: Verify HTTP 400 Bad Request.
        mockMvc.perform(post("/cart/products/{productId}", productId).principal(principal))
                .andExpect(status().isBadRequest());

        // Verify that the authenticated customer was retrieved.
        verify(userService, times(1)).getByUserName("user");

        // Verify that the correct IDs were submitted to the service.
        verify(shoppingCartService, times(1)).addProduct(userId, productId);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenQuantityIsValid_shouldReturnUpdatedCartAndStatus200() throws Exception
    {   // Arrange
        int userId = 1;
        int productId = 1;

        Principal principal = () -> "user";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        Product product = new Product(
                productId,
                "The Legend of Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "Open-world adventure game for Nintendo Switch.",
                "Adventure",
                50,
                true,
                "zelda-botw.jpg"
        );

        // Create the expected updated shopping cart.
        ShoppingCartItem cartItem = new ShoppingCartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(5);

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.add(cartItem);

        when(userService.getByUserName("user")).thenReturn(user);

        when(shoppingCartService.updateQuantity(userId, productId, 5)).thenReturn(shoppingCart);

        // Act and Assert
        mockMvc.perform(put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("""
                                    {
                                        "quantity": 5
                                    }
                                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isMap())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items['1'].product.productId")
                        .value(1))
                .andExpect(jsonPath("$.items['1'].quantity")
                        .value(5))
                .andExpect(jsonPath("$.items['1'].discountPercent")
                        .value(0))
                .andExpect(jsonPath("$.items['1'].lineTotal")
                        .value(299.95))
                .andExpect(jsonPath("$.total").value(299.95));

        // Verify that the correct customer and quantity were used.
        verify(userService, times(1)).getByUserName("user");

        verify(shoppingCartService, times(1))
                .updateQuantity(userId, productId, 5);

        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenQuantityIsZero_shouldReturnEmptyCartAndStatus200() throws Exception
    {   // Arrange
        int userId = 1;
        int productId = 1;

        Principal principal = () -> "user";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        ShoppingCart shoppingCart = new ShoppingCart();

        when(userService.getByUserName("user")).thenReturn(user);

        when(shoppingCartService.updateQuantity(userId, productId, 0))
                .thenReturn(shoppingCart);

        // Act and Assert
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("""
                                    {
                                        "quantity": 0
                                    }
                                    """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isMap())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));

        // Verify that zero was passed to the service.
        verify(userService, times(1)).getByUserName("user");

        verify(shoppingCartService, times(1))
                .updateQuantity(userId, productId, 0);

        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenQuantityIsMissing_shouldReturnStatus400() throws Exception
    {   // Arrange
        int userId = 1;
        int productId = 1;

        Principal principal = () -> "user";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        when(userService.getByUserName("user")).thenReturn(user);

        when(shoppingCartService.updateQuantity(userId, productId, null))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Quantity must be zero or greater"));

        // Act and Assert
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("{}")
                ).andExpect(status().isBadRequest());

        // Verify that a missing quantity remained null.
        verify(userService, times(1)).getByUserName("user");

        verify(shoppingCartService, times(1))
                .updateQuantity(userId, productId, null);

        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenQuantityExceedsStock_shouldReturnStatus400() throws Exception
    {   // Arrange
        int userId = 1;
        int productId = 1;

        Principal principal = () -> "user";

        // Mock the authenticated customer.
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate the service rejecting insufficient stock.
        when(shoppingCartService.updateQuantity(
                userId, productId, 51))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient product stock"));

        // Act and Assert
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("""
                                    {
                                        "quantity": 51
                                    }
                                    """)
                )
                .andExpect(status().isBadRequest());

        // Verify that the authenticated customer was retrieved.
        verify(userService, times(1)).getByUserName("user");

        // Verify that the correct quantity was passed to the service.
        verify(shoppingCartService, times(1))
                .updateQuantity(userId, productId, 51);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenProductDoesNotExist_shouldReturnStatus404() throws Exception
    {   // Arrange
        int userId = 1;
        int productId = 99999;

        Principal principal = () -> "user";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate the service rejecting a nonexistent product.
        when(shoppingCartService.updateQuantity(
                userId, productId, 2))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"));

        // Act and Assert
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("""
                                    {
                                        "quantity": 2
                                    }
                                    """)
                ).andExpect(status().isNotFound());

        // Verify the correct customer and product IDs were used.
        verify(userService, times(1)).getByUserName("user");

        verify(shoppingCartService, times(1))
                .updateQuantity(userId, productId, 2);

        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenProductIsNotInCustomerCart_shouldReturnStatus404() throws Exception
    {   // Arrange
        int userId = 1;
        int productId = 8;

        Principal principal = () -> "user";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate the product not belonging to this customer's cart.
        when(shoppingCartService.updateQuantity(
                userId, productId, 3))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found in shopping cart"));

        // Act and Assert
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("""
                                    {
                                        "quantity": 3
                                    }
                                    """)
                ).andExpect(status().isNotFound());

        // Verify that the authenticated customer's ID was used.
        verify(userService, times(1)).getByUserName("user");

        verify(shoppingCartService, times(1))
                .updateQuantity(userId, productId, 3);

        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenQuantityIsNegative_shouldReturnStatus400() throws Exception
    {   // Arrange
        int userId = 1;
        int productId = 1;

        Principal principal = () -> "user";

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        when(userService.getByUserName("user")).thenReturn(user);

        // Simulate the service rejecting a negative quantity.
        when(shoppingCartService.updateQuantity(
                userId, productId, -1))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Quantity must be zero or greater"));

        // Act and Assert
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("""
                                    {
                                        "quantity": -1
                                    }
                                    """)
                ).andExpect(status().isBadRequest());

        // Verify that the submitted quantity reached the service.
        verify(userService, times(1)).getByUserName("user");

        verify(shoppingCartService, times(1))
                .updateQuantity(userId, productId, -1);

        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenRequestBodyIsMissing_shouldReturnStatus400() throws Exception
    {
        // Arrange
        int productId = 1;

        Principal principal = () -> "user";

        // Act and Assert: Send a PUT request without a body.
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                ).andExpect(status().isBadRequest());

        // Verify that Spring rejected the request before
        // calling either service.
        verifyNoInteractions(userService, shoppingCartService);
    }
    @Test
    void updateQuantity_whenJsonIsMalformed_shouldReturnStatus400() throws Exception
    {   // Arrange
        int productId = 1;

        Principal principal = () -> "user";

        // Act and Assert: Send incomplete JSON.
        mockMvc.perform(
                        put("/cart/products/{productId}", productId)
                                .principal(principal)
                                .contentType("application/json")
                                .content("{\"quantity\":")
                ).andExpect(status().isBadRequest());

        // Verify that neither service was called.
        verifyNoInteractions(userService, shoppingCartService);
    }
    @Test
    void clearCart_whenCustomerIsAuthenticated_shouldReturnEmptyCartAndStatus200()
            throws Exception
    {   // Arrange
        int userId = 1;

        Principal principal = () -> "user";

        // Mock the authenticated customer.
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        // Create the expected empty shopping cart.
        ShoppingCart shoppingCart = new ShoppingCart();

        // Mock retrieval of the authenticated customer.
        when(userService.getByUserName("user")).thenReturn(user);

        // Mock the service returning an empty cart.
        when(shoppingCartService.clearCart(userId)).thenReturn(shoppingCart);

        // Act and Assert: Send the DELETE request.
        mockMvc.perform(delete("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isMap())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));

        // Verify that the authenticated customer was retrieved.
        verify(userService, times(1)).getByUserName("user");

        // Verify that the correct customer's cart was cleared.
        verify(shoppingCartService, times(1)).clearCart(userId);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
    @Test
    void clearCart_whenCalledRepeatedly_shouldReturnEmptyCartAndStatus200() throws Exception
    {   // Arrange
        int userId = 3;

        Principal principal = () -> "george";

        // Mock George's user information.
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        // Mock retrieval of George's account.
        when(userService.getByUserName("george")).thenReturn(user);

        // Return an empty shopping cart for both requests.
        when(shoppingCartService.clearCart(userId))
                .thenReturn(new ShoppingCart(), new ShoppingCart());

        // Act and Assert: Clear the shopping cart.
        mockMvc.perform(delete("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));

        // Clear the shopping cart a second time.
        mockMvc.perform(delete("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));

        // Verify that George was identified for both requests.
        verify(userService, times(2)).getByUserName("george");

        // Verify that both requests targeted George's cart.
        verify(shoppingCartService, times(2)).clearCart(userId);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(userService, shoppingCartService);
    }
}