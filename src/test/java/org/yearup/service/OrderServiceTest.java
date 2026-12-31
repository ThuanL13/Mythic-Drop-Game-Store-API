package org.yearup.service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.CartItem;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.ProductRepository;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    // Mock the database repositories and supporting services.
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderLineItemRepository orderLineItemRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ShoppingCartRepository shoppingCartRepository;
    @Mock
    private ProfileService profileService;
    @Mock
    private ShoppingCartService shoppingCartService;
    @Mock
    private UserRepository userRepository;
    // Inject all mocked dependencies into the service being tested.
    @InjectMocks
    private OrderService orderService;
    @Test
    void checkout_whenCartIsValid_shouldCreateOrderAndClearCart() {
        // Arrange
        int userId = 3;
        int generatedOrderId = 100;

        // Mock the customer whose row will be locked.
        User user = mock(User.class);

        // Create George's shipping profile.
        Profile profile = new Profile(
                userId,
                "George",
                "Jetson",
                "800-555-9876",
                "george.jetson@email.com",
                "123 Birch Parkway",
                "Dallas",
                "TX",
                "75051"
        );

        // Create the first product with 20 units in stock.
        Product firstProduct = new Product();

        firstProduct.setProductId(8);
        firstProduct.setName("The Last of Us Part II");
        firstProduct.setPrice(new BigDecimal("39.99"));
        firstProduct.setStock(20);
        // Create the second product with 25 units in stock.
        Product secondProduct = new Product();

        secondProduct.setProductId(10);
        secondProduct.setName("Gears 5");
        secondProduct.setPrice(new BigDecimal("29.99"));
        secondProduct.setStock(25);

        // Create the first shopping cart item.
        CartItem firstCartItem = new CartItem();

        firstCartItem.setUserId(userId);
        firstCartItem.setProductId(8);
        firstCartItem.setQuantity(2);

        // Create the second shopping cart item.
        CartItem secondCartItem = new CartItem();

        secondCartItem.setUserId(userId);
        secondCartItem.setProductId(10);
        secondCartItem.setQuantity(1);

        // Mock customer locking.
        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));

        // Mock the customer's shopping cart.
        // Return the items in reverse order to test sorting.
        when(shoppingCartRepository.findByUserId(userId))
                .thenReturn(List.of(secondCartItem, firstCartItem));

        // Mock the customer's shipping profile.
        when(profileService.getByUserId(userId)).thenReturn(profile);

        // Mock product locking and retrieval.
        when(productRepository.findByIdForUpdate(8))
                .thenReturn(Optional.of(firstProduct));

        when(productRepository.findByIdForUpdate(10))
                .thenReturn(Optional.of(secondProduct));

        // Simulate MySQL generating an order ID.
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);

                    order.setOrderId(generatedOrderId);
                    return order;
                });

        // Act
        Order result = orderService.checkout(userId);
        // Assert
        // Verify the returned order and generated ID.
        assertNotNull(result);
        assertEquals(generatedOrderId, result.getOrderId());
        assertEquals(userId, result.getUserId());
        assertNotNull(result.getDate());

        // Verify the shipping information was preserved.
        assertEquals("123 Birch Parkway", result.getAddress());
        assertEquals("Dallas", result.getCity());
        assertEquals("TX", result.getState());
        assertEquals("75051", result.getZip());

        // Verify free shipping.
        assertEquals(new BigDecimal("0.00"), result.getShippingAmount());

        // Capture the order line items passed to the repository.
        ArgumentCaptor<Iterable<OrderLineItem>> lineItemsCaptor = ArgumentCaptor.captor();

        verify(orderLineItemRepository, times(1))
                .saveAll(lineItemsCaptor.capture());

        // Convert the captured line items into a list.
        List<OrderLineItem> savedLineItems = new java.util.ArrayList<>();

        lineItemsCaptor.getValue().forEach(savedLineItems::add);

        // Verify one order line was created per product.
        assertEquals(2, savedLineItems.size());

        OrderLineItem firstLine = savedLineItems.get(0);
        OrderLineItem secondLine = savedLineItems.get(1);

        // Verify the first purchased product.
        assertEquals(generatedOrderId, firstLine.getOrderId());
        assertEquals(8, firstLine.getProductId());
        assertEquals(2, firstLine.getQuantity());

        assertEquals(new BigDecimal("39.99"), firstLine.getSalesPrice());
        assertEquals(new BigDecimal("0.00"), firstLine.getDiscount());

        // Verify the second purchased product.
        assertEquals(generatedOrderId, secondLine.getOrderId());
        assertEquals(10, secondLine.getProductId());
        assertEquals(1, secondLine.getQuantity());

        assertEquals(new BigDecimal("29.99"), secondLine.getSalesPrice());

        assertEquals(new BigDecimal("0.00"), secondLine.getDiscount());

        // Calculate the purchase subtotal from saved order lines.
        BigDecimal subtotal = savedLineItems.stream()
                .map(line -> line.getSalesPrice().multiply(
                        BigDecimal.valueOf(line.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(new BigDecimal("109.97"), subtotal);

        // Verify the purchased quantities were deducted.
        assertEquals(18, firstProduct.getStock());
        assertEquals(24, secondProduct.getStock());

        // Verify the updated inventory was passed to be saved.
        verify(productRepository, times(1))
                .saveAll(List.of(firstProduct, secondProduct));

        // Verify the customer and products were locked.
        verify(userRepository, times(1))
                .findByIdForUpdate(userId);

        verify(productRepository, times(1))
                .findByIdForUpdate(8);

        verify(productRepository, times(1))
                .findByIdForUpdate(10);

        // Verify the customer's cart and profile were retrieved.
        verify(shoppingCartRepository, times(1))
                .findByUserId(userId);

        verify(profileService, times(1))
                .getByUserId(userId);

        // Verify exactly one order was saved.
        verify(orderRepository, times(1))
                .save(any(Order.class));

        // Verify only George's cart was cleared.
        verify(shoppingCartService, times(1))
                .clearCart(userId);

        verifyNoMoreInteractions(shoppingCartService);
    }
    @Test
    void checkout_whenCustomerDoesNotExist_shouldThrowNotFound() {
        // Arrange
        int userId = 999;
        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        assertEquals("Customer not found", exception.getReason());

        verify(userRepository, times(1)).findByIdForUpdate(userId);

        // Checkout should stop before accessing other dependencies.
        verifyNoInteractions(
                shoppingCartRepository,
                profileService,
                productRepository,
                orderRepository,
                orderLineItemRepository,
                shoppingCartService
        );
    }
    @Test
    void checkout_whenCartIsEmpty_shouldThrowBadRequest() {
        // Arrange
        int userId = 1;
        User user = mock(User.class);

        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of());

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Shopping cart is empty", exception.getReason());

        verify(userRepository, times(1)).findByIdForUpdate(userId);

        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        // No order or inventory operations should occur.
        verifyNoInteractions(
                profileService,
                productRepository,
                orderRepository,
                orderLineItemRepository,
                shoppingCartService
        );
    }
    @Test
    void checkout_whenProfileDoesNotExist_shouldThrowNotFound() {
        // Arrange
        int userId = 1;

        User user = mock(User.class);
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(1);
        cartItem.setQuantity(1);

        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cartItem));

        when(profileService.getByUserId(userId)).thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profile not found"));
        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        assertEquals("Profile not found", exception.getReason());

        verify(profileService, times(1)).getByUserId(userId);

        // Preserve the customer's cart and inventory.
        verifyNoInteractions(
                productRepository,
                orderRepository,
                orderLineItemRepository,
                shoppingCartService
        );
    }

    @Test
    void checkout_whenShippingAddressIsBlank_shouldThrowBadRequest() {
        // Arrange
        int userId = 1;
        User user = mock(User.class);

        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(1);
        cartItem.setQuantity(1);
        // Create a profile with a whitespace-only address.
        Profile profile = new Profile();

        profile.setUserId(userId);
        profile.setAddress("   ");
        profile.setCity("Dallas");
        profile.setState("TX");
        profile.setZip("75051");

        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cartItem));

        when(profileService.getByUserId(userId)).thenReturn(profile);

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Address is required for checkout", exception.getReason());

        verify(profileService, times(1)).getByUserId(userId);

        // Invalid shipping details should prevent order creation.
        verifyNoInteractions(
                productRepository,
                orderRepository,
                orderLineItemRepository,
                shoppingCartService
        );
    }
    @Test
    void checkout_whenShippingAddressIsTooLong_shouldThrowBadRequest() {
        // Arrange
        int userId = 1;

        User user = mock(User.class);

        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(1);
        cartItem.setQuantity(1);

        Profile profile = new Profile();
        profile.setUserId(userId);

        // Generate an address containing 201 characters.
        profile.setAddress("A".repeat(201));

        profile.setCity("Dallas");
        profile.setState("TX");
        profile.setZip("75051");

        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cartItem));

        when(profileService.getByUserId(userId)).thenReturn(profile);

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Address cannot exceed 200 characters", exception.getReason());

        verify(profileService, times(1)).getByUserId(userId);

        // Prevent database writes when validation fails.
        verifyNoInteractions(
                productRepository,
                orderRepository,
                orderLineItemRepository,
                shoppingCartService
        );
    }
    @Test
    void checkout_whenProductDoesNotExist_shouldThrowNotFound() {
        // Arrange
        int userId = 1;
        int productId = 999;

        User user = mock(User.class);

        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartItem.setQuantity(1);

        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setAddress("789 Oak Avenue");
        profile.setCity("Dallas");
        profile.setState("TX");
        profile.setZip("75051");

        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cartItem));

        when(profileService.getByUserId(userId)).thenReturn(profile);

        when(productRepository.findByIdForUpdate(productId))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                orderService.checkout(userId));
        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Product not found", exception.getReason());

        verify(productRepository, times(1))
                .findByIdForUpdate(productId);

        // Verify inventory was not updated.
        verify(productRepository, never()).saveAll(any());

        // No order should be created or cart cleared.
        verifyNoInteractions(orderRepository, orderLineItemRepository, shoppingCartService);
    }

    // Creates a valid shipping profile for checkout tests.
    private Profile createValidProfile(int userId) {

        Profile profile = new Profile();

        profile.setUserId(userId);
        profile.setAddress("789 Oak Avenue");
        profile.setCity("Dallas");
        profile.setState("TX");
        profile.setZip("75051");

        return profile;
    }

    // Creates a shopping cart item with the requested quantity.
    private CartItem createCartItem(
            int userId, int productId, int quantity) {

        CartItem cartItem = new CartItem();

        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartItem.setQuantity(quantity);

        return cartItem;
    }

    // Creates a product with a specified price and stock quantity.
    private Product createProduct(
            int productId, BigDecimal price, int stock) {

        Product product = new Product();

        product.setProductId(productId);
        product.setName("The Legend of Zelda: Breath of the Wild");
        product.setPrice(price);
        product.setStock(stock);

        return product;
    }
    // Mocks the dependencies required for a single-product checkout.
    private void mockCheckoutDependencies(int userId, CartItem cartItem, Product product) {
        User user = mock(User.class);
        when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cartItem));

        when(profileService.getByUserId(userId)).thenReturn(createValidProfile(userId));

        when(productRepository.findByIdForUpdate(cartItem.getProductId()))
                .thenReturn(Optional.of(product));
    }
    @Test
    void checkout_whenStockIsInsufficient_shouldThrowBadRequest() {
        // Arrange
        int userId = 1;

        CartItem cartItem = createCartItem(userId, 1, 6);
        Product product = createProduct(
                1, new BigDecimal("59.99"), 5);

        mockCheckoutDependencies(userId, cartItem, product);
        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.checkout(userId));
        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Insufficient stock for " + product.getName(),
                exception.getReason());

        // Verify the original inventory remains unchanged.
        assertEquals(5, product.getStock());
        verify(productRepository, never()).saveAll(any());

        // No order should be created or cart cleared.
        verifyNoInteractions(
                orderRepository,
                orderLineItemRepository,
                shoppingCartService
        );
    }
    @Test
    void checkout_whenQuantityIsZero_shouldThrowBadRequest() {
        // Arrange
        int userId = 1;

        CartItem cartItem = createCartItem(userId, 1, 0);
        Product product = createProduct(
                1, new BigDecimal("59.99"), 50);

        mockCheckoutDependencies(userId, cartItem, product);
        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Invalid shopping cart quantity",
                exception.getReason());

        assertEquals(50, product.getStock());
        verify(productRepository, never()).saveAll(any());
        verifyNoInteractions(
                orderRepository,
                orderLineItemRepository,
                shoppingCartService);
    }
    @Test
    void checkout_whenQuantityIsNegative_shouldThrowBadRequest() {
        // Arrange
        int userId = 1;

        CartItem cartItem = createCartItem(userId, 1, -2);

        Product product = createProduct(
                1, new BigDecimal("59.99"), 50);

        mockCheckoutDependencies(userId, cartItem, product);
        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Invalid shopping cart quantity",
                exception.getReason());

        // Negative quantities must not increase inventory.
        assertEquals(50, product.getStock());
        verify(productRepository, never()).saveAll(any());

        verifyNoInteractions(
                orderRepository,
                orderLineItemRepository,
                shoppingCartService);
    }
    @Test
    void checkout_whenProductPriceIsNegative_shouldThrowBadRequest() {
        // Arrange
        int userId = 1;

        CartItem cartItem = createCartItem(userId, 1, 1);

        Product product = createProduct(1, new BigDecimal("-9.99"), 50);

        mockCheckoutDependencies(userId, cartItem, product);
        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.checkout(userId));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid product price", exception.getReason());

        assertEquals(50, product.getStock());

        verify(productRepository, never()).saveAll(any());

        verifyNoInteractions(
                orderRepository,
                orderLineItemRepository,
                shoppingCartService);
    }
    @Test
    void checkout_whenQuantityEqualsStock_shouldReduceStockToZero() {
        // Arrange
        int userId = 1;
        CartItem cartItem = createCartItem(userId, 1, 5);

        Product product = createProduct(1, new BigDecimal("59.99"), 5);

        mockCheckoutDependencies(userId, cartItem, product);
        // Simulate MySQL generating the order ID.
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setOrderId(101);

            return order;
        });

        // Act
        Order result = orderService.checkout(userId);

        // Assert
        assertNotNull(result);
        assertEquals(101, result.getOrderId());
        assertEquals(userId, result.getUserId());

        // Verify that all remaining units were purchased.
        assertEquals(0, product.getStock());

        verify(orderRepository, times(1)).save(any(Order.class));

        verify(orderLineItemRepository, times(1)).saveAll(any());

        verify(productRepository, times(1)).saveAll(List.of(product));

        verify(shoppingCartService, times(1)).clearCart(userId);
    }
    @Test
    void checkout_whenOrderSaveFails_shouldNotClearCart() {
        // Arrange
        int userId = 1;

        CartItem cartItem = createCartItem(userId, 1, 2);

        Product product = createProduct(1, new BigDecimal("59.99"), 50);
        mockCheckoutDependencies(userId, cartItem, product);

        // Simulate a database failure when saving the order.
        when(orderRepository.save(any(Order.class))).thenThrow(new DataIntegrityViolationException(
                "Unable to save order"));

        // Act
        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class, () -> orderService.checkout(userId)
        );
        // Assert
        assertEquals("Unable to save order", exception.getMessage()
        );
        assertEquals(50, product.getStock());
        verify(orderRepository, times(1)).save(any(Order.class));

        verify(productRepository, never()).saveAll(any());
        // Checkout must stop before saving lines or clearing the cart.
        verifyNoInteractions(orderLineItemRepository, shoppingCartService);
    }
    @Test
    void checkout_whenOrderLineSaveFails_shouldNotClearCart() {
        // Arrange
        int userId = 1;

        CartItem cartItem = createCartItem(userId, 1, 2);

        Product product = createProduct(1, new BigDecimal("59.99"), 50);

        mockCheckoutDependencies(userId, cartItem, product);
        // Simulate successful order creation.
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setOrderId(102);
            return order;
        });

        // Simulate a failure while saving purchased products.
        when(orderLineItemRepository.saveAll(any())).thenThrow(new DataIntegrityViolationException(
                "Unable to save order line items"));

        // Act
        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class,
                () -> orderService.checkout(userId));

        // Assert
        assertEquals("Unable to save order line items", exception.getMessage());

        verify(orderRepository, times(1)).save(any(Order.class));

        verify(orderLineItemRepository, times(1)).saveAll(any());

        // Inventory should not be deducted.
        assertEquals(50, product.getStock());

        verify(productRepository, never()).saveAll(any());

        // The customer's cart must remain untouched.
        verifyNoInteractions(shoppingCartService);
    }

}
