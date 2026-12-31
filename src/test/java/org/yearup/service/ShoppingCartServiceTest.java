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
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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

    @Mock
    private org.yearup.repository.UserRepository userRepository;

    @org.junit.jupiter.api.BeforeEach
    void allowCustomerLock() {
        lenient().when(userRepository.findByIdForUpdate(anyInt())).thenAnswer(call ->
                java.util.Optional.of(new org.yearup.models.User(call.getArgument(0), "test", "test", "ROLE_USER")));
    }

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
    @Test
    void addProduct_whenProductIsNotInCart_shouldCreateNewCartItem()
    {   // Arrange: Identify the customer and requested product.
        int userId = 1;
        int productId = 1;

        // Create a product with 50 units available in stock.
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

        // Create the cart item that represents the saved database row.
        CartItem savedCartItem = new CartItem();
        savedCartItem.setCartItemId(1);
        savedCartItem.setUserId(userId);
        savedCartItem.setProductId(productId);
        savedCartItem.setQuantity(1);

        // Mock the requested product lookup.
        when(productService.getById(productId)).thenReturn(product);

        // Simulate a product that is not already in the user's cart.
        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(null);

        // Mock the database save operation.
        when(shoppingCartRepository.save(any(CartItem.class))).thenReturn(savedCartItem);

        // Mock retrieval of the updated shopping cart.
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(savedCartItem));

        // Act: Add the product to the shopping cart.
        ShoppingCart result = shoppingCartService.addProduct(userId, productId);

        // Assert: Verify the updated shopping cart.
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertTrue(result.contains(productId));

        // Verify the returned shopping cart item.
        ShoppingCartItem resultItem = result.get(productId);

        assertSame(product, resultItem.getProduct());
        assertEquals(1, resultItem.getQuantity());
        assertEquals(BigDecimal.ZERO, resultItem.getDiscountPercent());
        assertEquals(new BigDecimal("59.99"), resultItem.getLineTotal());
        assertEquals(new BigDecimal("59.99"), result.getTotal());

        // Capture the actual cart item passed to the repository.
        ArgumentCaptor<CartItem> cartItemCaptor = ArgumentCaptor.forClass(CartItem.class);

        verify(shoppingCartRepository, times(1)).save(cartItemCaptor.capture());

        CartItem capturedCartItem = cartItemCaptor.getValue();

        // Verify that the correct database values were submitted.
        assertEquals(userId, capturedCartItem.getUserId());
        assertEquals(productId, capturedCartItem.getProductId());
        assertEquals(1, capturedCartItem.getQuantity());

        // Verify that adding to the cart did not reduce inventory.
        assertEquals(50, product.getStock());

        // Verify repository and service interactions.
        verify(shoppingCartRepository, times(1)).findByUserIdAndProductId(userId, productId);

        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        verify(productService, times(2)).getById(productId);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void addProduct_whenProductIsAlreadyInCart_shouldIncrementQuantity()
    {   // Arrange: Identify the customer and requested product.
        int userId = 1;
        int productId = 1;

        // Create a product with sufficient available stock.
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

        // Create an existing shopping cart database record.
        CartItem existingCartItem = new CartItem();
        existingCartItem.setCartItemId(5);
        existingCartItem.setUserId(userId);
        existingCartItem.setProductId(productId);
        existingCartItem.setQuantity(1);

        // Mock the requested product lookup.
        when(productService.getById(productId)).thenReturn(product);

        // Simulate finding the product in the user's existing cart.
        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(existingCartItem);

        // Mock saving the existing cart item.
        when(shoppingCartRepository.save(existingCartItem)).thenReturn(existingCartItem);

        // Mock retrieval of the updated shopping cart.
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(existingCartItem));

        // Act: Add the same product to the shopping cart again.
        ShoppingCart result = shoppingCartService.addProduct(userId, productId);

        // Assert: Verify that only one distinct product exists.
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertTrue(result.contains(productId));

        // Verify that the existing database record was preserved.
        assertEquals(5, existingCartItem.getCartItemId());
        assertEquals(userId, existingCartItem.getUserId());
        assertEquals(productId, existingCartItem.getProductId());

        // Verify that the existing quantity increased by one.
        assertEquals(2, existingCartItem.getQuantity());

        // Verify the returned shopping cart item.
        ShoppingCartItem resultItem = result.get(productId);

        assertSame(product, resultItem.getProduct());
        assertEquals(2, resultItem.getQuantity());
        assertEquals(BigDecimal.ZERO, resultItem.getDiscountPercent());

        // Verify the recalculated line total and cart total.
        assertEquals(new BigDecimal("119.98"), resultItem.getLineTotal());

        assertEquals(new BigDecimal("119.98"), result.getTotal());

        // Verify that inventory stock remained unchanged.
        assertEquals(50, product.getStock());

        // Verify that the original cart item was saved.
        verify(shoppingCartRepository, times(1)).save(same(existingCartItem));

        // Verify repository and service interactions.
        verify(shoppingCartRepository, times(1)).findByUserIdAndProductId(userId, productId);

        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        verify(productService, times(2)).getById(productId);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void addProduct_whenProductDoesNotExist_shouldThrowNotFound()
    {   // Arrange: Identify the customer and nonexistent product.
        int userId = 1;
        int productId = 99999;

        // Simulate a product that does not exist in the database.
        when(productService.getById(productId)).thenReturn(null);

        // Act: Attempt to add the nonexistent product.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                shoppingCartService.addProduct(userId, productId));

        // Assert: Verify the correct HTTP status.
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Verify the exception reason.
        assertEquals("Product not found", exception.getReason());

        // Verify that the requested product was looked up.
        verify(productService, times(1)).getById(productId);

        // Verify that no shopping cart operations occurred.
        verifyNoInteractions(shoppingCartRepository);

        // Verify that no unexpected product operations occurred.
        verifyNoMoreInteractions(productService);
    }
    @Test
    void addProduct_whenProductIsOutOfStock_shouldThrowBadRequest()
    {   // Arrange: Identify the customer and requested product.
        int userId = 1;
        int productId = 1;

        // Create a product with zero available stock.
        Product product = new Product(
                productId,
                "Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "An open-world adventure game.",
                "Adventure",
                0,
                true,
                "zelda.jpg"
        );

        // Mock the requested product lookup.
        when(productService.getById(productId)).thenReturn(product);

        // Simulate a product that is not already in the cart.
        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(null);

        // Act: Attempt to add the out-of-stock product.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                shoppingCartService.addProduct(userId, productId));

        // Assert: Verify the correct HTTP status.
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        // Verify the insufficient-stock exception reason.
        assertEquals("Insufficient product stock", exception.getReason());

        // Verify that inventory stock remained unchanged.
        assertEquals(0, product.getStock());

        // Verify that the requested product was retrieved.
        verify(productService, times(1)).getById(productId);

        // Verify that the user's existing cart item was checked.
        verify(shoppingCartRepository, times(1)).findByUserIdAndProductId(userId, productId);

        // Verify that no shopping cart record was saved.
        verify(shoppingCartRepository, never()).save(any(CartItem.class));

        // Verify that the updated shopping cart was not retrieved.
        verify(shoppingCartRepository, never()).findByUserId(userId);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void addProduct_whenCartQuantityExceedsStock_shouldThrowBadRequest()
    {   // Arrange: Identify the customer and requested product.
        int userId = 1;
        int productId = 1;

        // Create a product with only five available units.
        Product product = new Product(
                productId,
                "Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "An open-world adventure game.",
                "Adventure",
                5,
                true,
                "zelda.jpg"
        );
        // Create an existing cart item at the inventory limit.
        CartItem existingCartItem = new CartItem();
        existingCartItem.setCartItemId(5);
        existingCartItem.setUserId(userId);
        existingCartItem.setProductId(productId);
        existingCartItem.setQuantity(5);

        // Mock the requested product lookup.
        when(productService.getById(productId)).thenReturn(product);

        // Mock the existing shopping cart item.
        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(existingCartItem);

        // Act: Attempt to increase the cart quantity to six.
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                shoppingCartService.addProduct(userId, productId));

        // Assert: Verify the correct HTTP status.
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        // Verify the insufficient-stock exception reason.
        assertEquals("Insufficient product stock", exception.getReason());

        // Verify that the original cart item remained unchanged.
        assertEquals(5, existingCartItem.getCartItemId());
        assertEquals(userId, existingCartItem.getUserId());
        assertEquals(productId, existingCartItem.getProductId());
        assertEquals(5, existingCartItem.getQuantity());

        // Verify that inventory stock remained unchanged.
        assertEquals(5, product.getStock());

        // Verify the requested product lookup.
        verify(productService, times(1)).getById(productId);

        // Verify the existing cart item lookup.
        verify(shoppingCartRepository, times(1)).findByUserIdAndProductId(userId, productId);

        // Verify that no shopping cart item was saved.
        verify(shoppingCartRepository, never()).save(any(CartItem.class));

        // Verify that the updated cart was not retrieved.
        verify(shoppingCartRepository, never()).findByUserId(userId);

        // Verify that no unexpected operations occurred.
        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenQuantityIncreases_shouldSaveUpdatedQuantity() {
        // Arrange
        int userId = 1;
        int productId = 1;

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

        // Create an existing cart item with a quantity of two.
        CartItem existingCartItem = new CartItem();
        existingCartItem.setCartItemId(5);
        existingCartItem.setUserId(userId);
        existingCartItem.setProductId(productId);
        existingCartItem.setQuantity(2);

        // Mock the product and shopping cart repository responses.
        when(productService.getById(productId)).thenReturn(product);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId))
                .thenReturn(existingCartItem);

        when(shoppingCartRepository.save(existingCartItem)).thenReturn(existingCartItem);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(existingCartItem));

        // Act
        ShoppingCart result = shoppingCartService.updateQuantity(userId, productId, 5);

        // Assert
        assertEquals(1, result.getItems().size());
        assertTrue(result.contains(productId));

        ShoppingCartItem resultItem = result.get(productId);

        assertSame(product, resultItem.getProduct());
        assertEquals(5, resultItem.getQuantity());
        assertEquals(5, existingCartItem.getQuantity());
        assertEquals(5, existingCartItem.getCartItemId());
        assertEquals(userId, existingCartItem.getUserId());
        assertEquals(productId, existingCartItem.getProductId());

        assertEquals(BigDecimal.ZERO, resultItem.getDiscountPercent());
        assertEquals(new BigDecimal("299.95"), resultItem.getLineTotal());
        assertEquals(new BigDecimal("299.95"), result.getTotal());

        // Verify that updating the cart did not reduce inventory.
        assertEquals(50, product.getStock());

        // Verify the expected repository and service interactions.
        verify(shoppingCartRepository, times(1))
                .findByUserIdAndProductId(userId, productId);

        verify(shoppingCartRepository, times(1))
                .save(same(existingCartItem));

        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        verify(productService, times(2)).getById(productId);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenQuantityDecreases_shouldSaveUpdatedQuantity() {
        // Arrange
        int userId = 1;
        int productId = 1;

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

        // Create an existing cart item with a quantity of five.
        CartItem existingCartItem = new CartItem();
        existingCartItem.setCartItemId(5);
        existingCartItem.setUserId(userId);
        existingCartItem.setProductId(productId);
        existingCartItem.setQuantity(5);

        when(productService.getById(productId)).thenReturn(product);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId))
                .thenReturn(existingCartItem);

        when(shoppingCartRepository.save(existingCartItem)).thenReturn(existingCartItem);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(existingCartItem));

        // Act
        ShoppingCart result = shoppingCartService.updateQuantity(userId, productId, 2);

        // Assert
        assertEquals(1, result.getItems().size());
        assertTrue(result.contains(productId));
        assertEquals(2, result.get(productId).getQuantity());
        assertEquals(2, existingCartItem.getQuantity());

        assertEquals(new BigDecimal("119.98"), result.get(productId).getLineTotal());

        assertEquals(new BigDecimal("119.98"), result.getTotal());

        // Verify that product inventory remains unchanged.
        assertEquals(50, product.getStock());

        verify(shoppingCartRepository, times(1))
                .findByUserIdAndProductId(userId, productId);

        verify(shoppingCartRepository, times(1)).save(same(existingCartItem));

        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        verify(productService, times(2)).getById(productId);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenQuantityIsZero_shouldRemoveOnlyRequestedItem() {
        // Arrange
        int userId = 3;
        int productId = 1;

        Product zelda = new Product(
                1,
                "The Legend of Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "Open-world adventure game for Nintendo Switch.",
                "Adventure",
                50,
                true,
                "zelda-botw.jpg"
        );

        Product lastOfUs = new Product(
                8,
                "The Last of Us Part II",
                new BigDecimal("39.99"),
                1,
                "Post-apocalyptic survival adventure continues.",
                "Action",
                20,
                false,
                "last-of-us-2.jpg"
        );

        Product gears = new Product(
                10,
                "Gears 5",
                new BigDecimal("29.99"),
                1,
                "Third-person shooter with intense combat action.",
                "Shooter",
                25,
                false,
                "gears-5.jpg"
        );

        // Create the Zelda cart item that will be removed.
        CartItem zeldaCartItem = new CartItem();
        zeldaCartItem.setCartItemId(1);
        zeldaCartItem.setUserId(userId);
        zeldaCartItem.setProductId(1);
        zeldaCartItem.setQuantity(1);

        // Create the cart items that should remain.
        CartItem lastOfUsCartItem = new CartItem();
        lastOfUsCartItem.setCartItemId(2);
        lastOfUsCartItem.setUserId(userId);
        lastOfUsCartItem.setProductId(8);
        lastOfUsCartItem.setQuantity(1);

        CartItem gearsCartItem = new CartItem();
        gearsCartItem.setCartItemId(3);
        gearsCartItem.setUserId(userId);
        gearsCartItem.setProductId(10);
        gearsCartItem.setQuantity(1);

        // Mock the requested product and existing cart item.
        when(productService.getById(1)).thenReturn(zelda);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId))
                .thenReturn(zeldaCartItem);

        // Simulate the remaining cart after Zelda is deleted.
        when(shoppingCartRepository.findByUserId(userId))
                .thenReturn(List.of(lastOfUsCartItem, gearsCartItem));

        when(productService.getById(8)).thenReturn(lastOfUs);

        when(productService.getById(10)).thenReturn(gears);

        // Act
        ShoppingCart result = shoppingCartService.updateQuantity(userId, productId, 0);

        // Assert
        assertEquals(2, result.getItems().size());

        // Verify that Zelda was removed.
        assertFalse(result.contains(1));

        // Verify that the other products remain unchanged.
        assertTrue(result.contains(8));
        assertTrue(result.contains(10));

        assertEquals(1, result.get(8).getQuantity());
        assertEquals(1, result.get(10).getQuantity());

        assertEquals(new BigDecimal("39.99"), result.get(8).getLineTotal());

        assertEquals(new BigDecimal("29.99"), result.get(10).getLineTotal());

        assertEquals(new BigDecimal("69.98"), result.getTotal());

        // Verify that inventory stock remains unchanged.
        assertEquals(50, zelda.getStock());
        assertEquals(20, lastOfUs.getStock());
        assertEquals(25, gears.getStock());

        // Verify that only Zelda's cart item was deleted.
        verify(shoppingCartRepository, times(1))
                .findByUserIdAndProductId(userId, productId);

        verify(shoppingCartRepository, times(1)).delete(same(zeldaCartItem));

        verify(shoppingCartRepository, never()).save(any(CartItem.class));

        verify(shoppingCartRepository, never()).deleteByUserId(anyInt());

        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        verify(productService, times(1)).getById(1);
        verify(productService, times(1)).getById(8);
        verify(productService, times(1)).getById(10);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenQuantityIsNull_shouldThrowBadRequest()
    {   // Arrange
        int userId = 1;
        int productId = 1;

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                        shoppingCartService.updateQuantity(userId, productId, null));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Quantity must be zero or greater", exception.getReason());

        // Verify that invalid requests never access the database.
        verifyNoInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenQuantityIsNegative_shouldThrowBadRequest()
    {   // Arrange
        int userId = 1;
        int productId = 1;

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                shoppingCartService.updateQuantity(userId, productId, -1));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Quantity must be zero or greater", exception.getReason());

        // Verify that no repository or product service calls occurred.
        verifyNoInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenProductDoesNotExist_shouldThrowNotFound()
    {   // Arrange
        int userId = 1;
        int productId = 99999;

        when(productService.getById(productId)).thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                shoppingCartService.updateQuantity(userId, productId, 2));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        assertEquals("Product not found", exception.getReason());

        // Verify that no cart records were accessed or modified.
        verify(productService, times(1)).getById(productId);
        verifyNoInteractions(shoppingCartRepository);
        verifyNoMoreInteractions(productService);
    }
    @Test
    void updateQuantity_whenProductIsNotInCustomerCart_shouldThrowNotFound()
    {   // Arrange
        int userId = 1;
        int productId = 8;

        Product product = new Product(
                productId,
                "The Last of Us Part II",
                new BigDecimal("39.99"),
                1,
                "Post-apocalyptic survival adventure continues.",
                "Action",
                20,
                false,
                "last-of-us-2.jpg"
        );

        when(productService.getById(productId)).thenReturn(product);

        // The product does not exist in this customer's cart.
        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                shoppingCartService.updateQuantity(userId, productId, 3));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        assertEquals("Product not found in shopping cart", exception.getReason());

        // Verify that the lookup used the correct customer ID.
        verify(shoppingCartRepository, times(1))
                .findByUserIdAndProductId(userId, productId);

        // Verify that no shopping cart records were modified.
        verify(shoppingCartRepository, never()).save(any(CartItem.class));

        verify(shoppingCartRepository, never()).delete(any(CartItem.class));

        verify(productService, times(1)).getById(productId);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenQuantityExceedsStock_shouldThrowBadRequest()
    {   // Arrange
        int userId = 1;
        int productId = 1;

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

        CartItem existingCartItem = new CartItem();
        existingCartItem.setCartItemId(5);
        existingCartItem.setUserId(userId);
        existingCartItem.setProductId(productId);
        existingCartItem.setQuantity(2);

        when(productService.getById(productId)).thenReturn(product);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId))
                .thenReturn(existingCartItem);

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                shoppingCartService.updateQuantity(userId, productId, 51));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Insufficient product stock", exception.getReason());

        // Verify that the original quantity and stock remain unchanged.
        assertEquals(2, existingCartItem.getQuantity());
        assertEquals(50, product.getStock());

        verify(shoppingCartRepository, times(1))
                .findByUserIdAndProductId(userId, productId);

        verify(shoppingCartRepository, never()).save(any(CartItem.class));

        verify(shoppingCartRepository, never()).delete(any(CartItem.class));

        verify(productService, times(1)).getById(productId);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void updateQuantity_whenQuantityEqualsStock_shouldSaveUpdatedQuantity()
    {   // Arrange
        int userId = 1;
        int productId = 1;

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

        CartItem existingCartItem = new CartItem();
        existingCartItem.setCartItemId(5);
        existingCartItem.setUserId(userId);
        existingCartItem.setProductId(productId);
        existingCartItem.setQuantity(2);

        when(productService.getById(productId)).thenReturn(product);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId))
                .thenReturn(existingCartItem);

        when(shoppingCartRepository.save(existingCartItem))
                .thenReturn(existingCartItem);

        when(shoppingCartRepository.findByUserId(userId))
                .thenReturn(List.of(existingCartItem));

        // Act
        ShoppingCart result = shoppingCartService
                .updateQuantity(userId, productId, 50);

        // Assert
        assertEquals(1, result.getItems().size());
        assertTrue(result.contains(productId));

        assertEquals(50, result.get(productId).getQuantity());
        assertEquals(50, existingCartItem.getQuantity());

        assertEquals(new BigDecimal("2999.50"), result.get(productId).getLineTotal());

        assertEquals(new BigDecimal("2999.50"), result.getTotal());

        // Verify that adding items to the cart does not reduce stock.
        assertEquals(50, product.getStock());

        verify(shoppingCartRepository, times(1))
                .findByUserIdAndProductId(userId, productId);

        verify(shoppingCartRepository, times(1)).save(same(existingCartItem));

        verify(shoppingCartRepository, times(1)).findByUserId(userId);

        verify(productService, times(2)).getById(productId);

        verifyNoMoreInteractions(shoppingCartRepository, productService);
    }
    @Test
    void clearCart_whenCartHasItems_shouldDeleteCustomerItemsAndReturnEmptyCart()
    {   // Arrange
        int userId = 1;

        // Act
        ShoppingCart result = shoppingCartService.clearCart(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotal());

        // Verify that only the specified customer's items were deleted.
        verify(shoppingCartRepository, times(1)).deleteByUserId(userId);

        // Verify that the entire shopping cart table was not cleared.
        verify(shoppingCartRepository, never()).deleteAll();

        // Verify that no product information was accessed or modified.
        verifyNoInteractions(productService);

        // Verify that no unexpected repository operations occurred.
        verifyNoMoreInteractions(shoppingCartRepository);
    }
    @Test
    void clearCart_whenCartIsAlreadyEmpty_shouldReturnEmptyCart()
    {   // Arrange
        int userId = 3;

        // Act
        ShoppingCart result = shoppingCartService.clearCart(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotal());

        // Verify that the deletion used the correct customer ID.
        verify(shoppingCartRepository, times(1)).deleteByUserId(userId);

        // Verify that no other repository operations occurred.
        verifyNoMoreInteractions(shoppingCartRepository);

        // Verify that product inventory was not accessed.
        verifyNoInteractions(productService);
    }

    @Test
    void addProduct_whenCustomerMissing_shouldRejectBeforeWriting() {
        when(userRepository.findByIdForUpdate(99999)).thenReturn(java.util.Optional.empty());
        var error = assertThrows(ResponseStatusException.class,
                () -> shoppingCartService.addProduct(99999, 1));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(shoppingCartRepository, productService);
    }
}
