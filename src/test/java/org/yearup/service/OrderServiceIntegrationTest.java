package org.yearup.service;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import org.yearup.models.CartItem;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.models.User;

import org.yearup.repository.CategoryRepository;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.ProductRepository;
import org.yearup.repository.ProfileRepository;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.repository.UserRepository;

import javax.sql.DataSource;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:checkouttest",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
@Import({
        OrderService.class,
        ProfileService.class,
        ShoppingCartService.class,
        ProductService.class
})
// Prevent the test itself from wrapping checkout
// inside another transaction.
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OrderServiceIntegrationTest {
    @Autowired
    private DataSource dataSource;

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderLineItemRepository orderLineItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Autowired
    private UserRepository userRepository;
    // Use the real shopping cart service, but allow
    // Mockito to simulate a failure after clearing it.
    @MockitoSpyBean
    private ShoppingCartService shoppingCartService;
    @Test
    void checkout_whenCartClearingFails_shouldRollbackAllChanges() throws Exception {
        // SAFETY CHECK:
        // Confirm we are using H2 instead of MySQL.
        try (Connection connection = dataSource.getConnection()) {
            String databaseUrl = connection.getMetaData().getURL();

            assertTrue(databaseUrl.startsWith("jdbc:h2:mem:"),
                    "Integration test must use an in-memory H2 database.");
        }
        // Arrange
        // Create an isolated test customer.
        User user = new User(0, "rollback-test-user", "test-password",
                "ROLE_USER");

        user = userRepository.saveAndFlush(user);
        int userId = user.getId();

        // Create the customer's shipping profile.
        Profile profile = new Profile(userId, "Test", "Customer", "800-555-0100",
                "test@example.com",
                "100 Test Avenue",
                "Dallas",
                "TX",
                "75051");

        profileRepository.saveAndFlush(profile);
        // Create a category for our test product.
        Category category = new Category(0, "Rollback Test Games",
                "Temporary integration test category");

        category = categoryRepository.saveAndFlush(category);
        // Create a product with 50 units in stock.
        Product product = new Product();

        product.setName("Rollback Test Game");
        product.setPrice(new BigDecimal("59.99"));
        product.setCategoryId(category.getCategoryId());
        product.setDescription("Temporary test product");
        product.setSubCategory("Adventure");
        product.setStock(50);
        product.setFeatured(false);
        product.setImageUrl("test.jpg");

        product = productRepository.saveAndFlush(product);

        int productId = product.getProductId();

        // Add two units to the customer's cart.
        CartItem cartItem = new CartItem();

        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartItem.setQuantity(2);

        shoppingCartRepository.saveAndFlush(cartItem);
        // Record the original database state.
        long originalOrderCount = orderRepository.count();

        long originalLineCount = orderLineItemRepository.count();

        assertEquals(50, product.getStock());
        assertEquals(1, shoppingCartRepository.findByUserId(userId).size());

        // Execute the real cart-clearing method,
        // flush database changes, then simulate a failure.
        doAnswer(invocation -> {
            invocation.callRealMethod();
            shoppingCartRepository.flush();

            // Verify changes are visible inside
            // the current checkout transaction.
            assertEquals(originalOrderCount + 1, orderRepository.count());

            assertEquals(originalLineCount + 1, orderLineItemRepository.count());

            assertEquals(48, productRepository.findById(productId)
                            .orElseThrow().getStock());

            assertTrue(shoppingCartRepository.findByUserId(userId).isEmpty());

            // Simulate an unexpected checkout failure.
            throw new IllegalStateException("Simulated checkout failure");

        }).when(shoppingCartService).clearCart(userId);
        // Act
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> orderService.checkout(userId));

        // Assert
        assertEquals("Simulated checkout failure", exception.getMessage());

        // Verify the order insertion was rolled back.
        assertEquals(originalOrderCount, orderRepository.count());

        // Verify the order line insertion was rolled back.
        assertEquals(originalLineCount, orderLineItemRepository.count());

        // Reload the product from the database.
        Product restoredProduct = productRepository.findById(productId).orElseThrow();

        // Verify the original inventory was restored.
        assertEquals(50, restoredProduct.getStock());

        // Reload the customer's shopping cart.
        List<CartItem> restoredCart = shoppingCartRepository.findByUserId(userId);

        // Verify the original cart was restored.
        assertEquals(1, restoredCart.size());

        assertEquals(productId, restoredCart.get(0).getProductId());

        assertEquals(userId, restoredCart.get(0).getUserId());

        assertEquals(2, restoredCart.get(0).getQuantity());

        // Verify checkout attempted to clear the cart.
        verify(shoppingCartService, times(1)).clearCart(userId);
    }
}
