package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.service.OrderHistoryService;
import org.yearup.service.UserService;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrderHistoryController {
    private final UserService users;
    private final OrderHistoryService orders;

    public OrderHistoryController(UserService users, OrderHistoryService orders) {
        this.users = users;
        this.orders = orders;
    }

    private int owner(Principal principal) {
        if (principal != null) {
            int id = users.getIdByUsername(principal.getName());
            if (id > 0) return id;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    @GetMapping
    public ResponseEntity<List<OrderHistoryService.Summary>> history(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(orders.history(owner(principal)));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderHistoryService.Receipt> detail(
            Principal principal, @PathVariable("orderId") int orderId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(orders.detail(owner(principal), orderId));
    }
}
