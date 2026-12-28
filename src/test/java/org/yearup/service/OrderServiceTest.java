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
}
