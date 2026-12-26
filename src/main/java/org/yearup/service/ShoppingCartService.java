package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    // Constructor injection provides the required dependencies.
    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository,
            ProductService productService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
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
}
