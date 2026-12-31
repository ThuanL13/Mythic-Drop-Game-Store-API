package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;
    private final org.yearup.repository.UserRepository userRepository;

    // Constructor injection provides the required dependencies.
    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository,
            ProductService productService, org.yearup.repository.UserRepository userRepository) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
        this.userRepository = userRepository;
    }
    private void lockCustomer(int userId) {
        userRepository.findByIdForUpdate(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Customer not found"));
    }
    public ShoppingCart getByUserId(int userId) {
        // Create an empty shopping cart for the current user.
        ShoppingCart shoppingCart = new ShoppingCart();

        // Retrieve only the cart items belonging to this user.
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        // Convert each database row into a detailed cart item.
        for (CartItem cartItem : cartItems)
        {   // Retrieve the full product information.
            Product product = productService.getById(cartItem.getProductId());

            // Create a shopping cart item with product details.
            ShoppingCartItem shoppingCartItem = new ShoppingCartItem();

            shoppingCartItem.setProduct(product);
            shoppingCartItem.setQuantity(cartItem.getQuantity());

            // Add the completed item to the shopping cart.
            shoppingCart.add(shoppingCartItem);
        }

        // Return the completed cart, including an empty cart
        // when the user has not added any products.
        return shoppingCart;
    }
    @Transactional
    public ShoppingCart addProduct(int userId, int productId)
    {
        lockCustomer(userId);
        // Retrieve the product that the customer wants to add.
        Product product = productService.getById(productId);

        // Prevent customers from adding nonexistent products.
        if (product == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );
        }
        // Check whether the product is already in this user's cart.
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // Determine the new quantity after adding one unit.
        int newQuantity = 1;

        if (cartItem != null) {
            newQuantity = cartItem.getQuantity() + 1;
        }

        // Prevent the cart quantity from exceeding available stock.
        if (newQuantity > product.getStock()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient product stock");
        }

        // Create a new cart row if the product is not already present.
        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
        }

        // Set the new quantity for either a new or existing cart item.
        cartItem.setQuantity(newQuantity);

        // Save the shopping cart item to the database.
        shoppingCartRepository.save(cartItem);

        // Return the complete updated shopping cart.
        return getByUserId(userId);
    }
    @Transactional
    public ShoppingCart updateQuantity(int userId, int productId, Integer quantity) {
        // Reject missing or negative quantities.
        if (quantity == null || quantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be zero or greater");
        }
        lockCustomer(userId);
        // Retrieve the requested product.
        Product product = productService.getById(productId);

        // Reject products that do not exist.
        if (product == null) {throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        // Retrieve the cart item belonging to this customer.
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // Reject products that are not in the customer's cart.
        if (cartItem == null) {throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Product not found in shopping cart");
        }

        // Remove the cart item when the requested quantity is zero.
        if (quantity == 0) {
            shoppingCartRepository.delete(cartItem);

            return getByUserId(userId);
        }

        // Reject quantities that exceed available inventory.
        if (quantity > product.getStock()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient product stock");
        }

        // Replace the existing quantity with the requested quantity.
        cartItem.setQuantity(quantity);

        // Persist the updated shopping cart item.
        shoppingCartRepository.save(cartItem);

        // Return the customer's updated shopping cart.
        return getByUserId(userId);
    }
    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        lockCustomer(userId);
        // Delete all shopping cart items belonging to this customer.
        shoppingCartRepository.deleteByUserId(userId);

        // Return an empty shopping cart after clearing the items.
        return new ShoppingCart();
    }
}
