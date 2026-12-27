package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.yearup.models.UpdateCartQuantityRequest;

import java.security.Principal;

@RestController
@RequestMapping("/cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    // Constructor injection provides the required services.
    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }
    // Retrieve the shopping cart for the authenticated user.
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {   // Retrieve the username from the authenticated user.
        String userName = principal.getName();

        // Find the corresponding user in the database.
        User user = userService.getByUserName(userName);

        // Retrieve the user's unique ID.
        int userId = user.getId();

        // Return only the shopping cart belonging to this user.
        return shoppingCartService.getByUserId(userId);
    }
    @PostMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingCart addProduct(@PathVariable("productId") int productId, Principal principal) {
        // Retrieve the username of the authenticated customer.
        String userName = principal.getName();

        // Retrieve the customer from the database.
        User user = userService.getByUserName(userName);

        // Retrieve the customer's unique user ID.
        int userId = user.getId();

        // Add the product and return the updated shopping cart.
        return shoppingCartService.addProduct(userId, productId);
    }
    @PutMapping("/products/{productId}")
    public ShoppingCart updateQuantity(@PathVariable("productId") int productId,
            @RequestBody UpdateCartQuantityRequest request,
            Principal principal) {
        // Retrieve the authenticated customer's username.
        String userName = principal.getName();

        // Retrieve the customer from the database.
        User user = userService.getByUserName(userName);

        // Retrieve the authenticated customer's ID.
        int userId = user.getId();

        // Update the requested product quantity and return the cart.
        return shoppingCartService.updateQuantity(userId, productId, request.getQuantity());
    }
    @DeleteMapping
    public ShoppingCart clearCart(Principal principal)
    {   // Retrieve the authenticated customer's username.
        String userName = principal.getName();

        // Retrieve the customer from the database.
        User user = userService.getByUserName(userName);

        // Retrieve the authenticated customer's ID.
        int userId = user.getId();

        // Clear only this customer's shopping cart.
        return shoppingCartService.clearCart(userId);
    }
}
