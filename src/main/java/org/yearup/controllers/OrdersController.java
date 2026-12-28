package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.yearup.models.Order;
import org.yearup.models.User;

import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

// Handles HTTP requests related to customer orders.
@RestController
@RequestMapping("/orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController {
    private final OrderService orderService;
    private final UserService userService;

    // Constructor injection provides the services
    // required to process customer checkout.
    public OrdersController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    // Creates an order from the authenticated customer's cart.
    // Returns HTTP 201 Created when checkout succeeds.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(Principal principal) {
        // Retrieve the authenticated customer's username.
        String userName = principal.getName();

        // Retrieve the customer from the database.
        User user = userService.getByUserName(userName);

        // Obtain the customer's unique user ID.
        int userId = user.getId();

        // Delegate checkout processing to the order service.
        return orderService.checkout(userId);
    }
}
