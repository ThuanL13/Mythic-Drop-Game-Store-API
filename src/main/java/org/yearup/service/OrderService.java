package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.yearup.models.Profile;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.ProductRepository;
import org.yearup.repository.ShoppingCartRepository;
import org.springframework.transaction.annotation.Transactional;

import org.yearup.models.CartItem;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Product;
import org.yearup.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Handles customer checkout and order creation.
@Service
public class OrderService {
    // Constructors
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ProductRepository productRepository;
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProfileService profileService;
    private final ShoppingCartService shoppingCartService;
    private final UserRepository userRepository;

    // Constructor injection allows Spring to provide the
    // repositories and services needed during checkout.
    public OrderService(
            OrderRepository orderRepository,
            OrderLineItemRepository orderLineItemRepository,
            ProductRepository productRepository,
            ShoppingCartRepository shoppingCartRepository,
            ProfileService profileService,
            ShoppingCartService shoppingCartService,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.productRepository = productRepository;
        this.shoppingCartRepository = shoppingCartRepository;
        this.profileService = profileService;
        this.shoppingCartService = shoppingCartService;
        this.userRepository = userRepository;
    }
    // Creates an order from the authenticated customer's cart.
    // All database changes succeed together or roll back together.
    @Transactional
    public Order checkout(int userId) {
        // Lock the customer before reading their shopping cart.
        // This serializes competing checkout requests for this user.
        userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Customer not found"));
        // Retrieve only the current customer's cart items.
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);
        // Prevent customers from placing empty orders.
        if (cartItems.isEmpty()) {throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Shopping cart is empty");
        }
        // Retrieve and validate the customer's shipping information.
        Profile profile = profileService.getByUserId(userId);
        validateShippingProfile(profile);

        // Process products in a consistent ID order to reduce
        // the risk of database deadlocks during checkout.
        List<CartItem> sortedCartItems = cartItems.stream().sorted(Comparator.comparingInt(
                        CartItem::getProductId))
                .toList();

        // Prepare the products and order lines before saving.
        List<Product> purchasedProducts = new ArrayList<>();
        List<OrderLineItem> orderLineItems = new ArrayList<>();

        for (CartItem cartItem : sortedCartItems) {
            // Lock the product and retrieve its current information.
            Product product = productRepository.findByIdForUpdate(cartItem.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found"));

            int quantity = cartItem.getQuantity();

            // Reject invalid quantities.
            if (quantity <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid shopping cart quantity");
            }
            // Verify that enough inventory is available.
            if (quantity > product.getStock()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Insufficient stock for " + product.getName());
            }
            // Reject invalid product prices.
            if (product.getPrice() == null || product.getPrice().signum() < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid product price");
            }

            // Preserve the product's current price and quantity.
            OrderLineItem orderLineItem = new OrderLineItem();
            orderLineItem.setProductId(product.getProductId());
            orderLineItem.setSalesPrice(product.getPrice());
            orderLineItem.setQuantity(quantity);
            orderLineItem.setDiscount(new BigDecimal("0.00"));
            orderLineItems.add(orderLineItem);
            purchasedProducts.add(product);
        }

        // Create the order using the customer's shipping information.
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now().withNano(0));
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(new BigDecimal("0.00"));

        // Save the order to obtain its generated order ID.
        Order savedOrder = orderRepository.save(order);

        // Connect every order line item to the saved order.
        for (OrderLineItem orderLineItem : orderLineItems) {
            orderLineItem.setOrderId(savedOrder.getOrderId());
        }

        // Save all purchased products as order line items.
        orderLineItemRepository.saveAll(orderLineItems);

        // Deduct the purchased quantities from inventory.
        for (int i = 0; i < purchasedProducts.size(); i++) {

            Product product = purchasedProducts.get(i);

            int purchasedQuantity =
                    orderLineItems.get(i).getQuantity();

            product.setStock(
                    product.getStock() - purchasedQuantity);
        }

        // Persist the updated inventory.
        productRepository.saveAll(purchasedProducts);

        // Clear only the current customer's shopping cart.
        shoppingCartService.clearCart(userId);

        // Return the newly created order.
        return savedOrder;
    }
    // Validates the customer's shipping information
    // before an order can be created.
    private void validateShippingProfile(Profile profile) {
        if (profile == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Shipping profile is required");
        }

        validateShippingField(
                profile.getAddress(), "Address", 100);

        validateShippingField(
                profile.getCity(), "City", 50);

        validateShippingField(
                profile.getState(), "State", 50);

        validateShippingField(
                profile.getZip(), "ZIP code", 20);
    }
    // Ensures a shipping field is present and fits
    // within the existing orders table column length.
    private void validateShippingField(String value, String fieldName, int maxLength) {
        // Reject missing, empty or whitespace-only values.
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required for checkout");
        }
        // Prevent values that exceed the database column size.
        if (value.length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, fieldName +
                    " cannot exceed "
                            + maxLength + " characters");
        }
    }
}
