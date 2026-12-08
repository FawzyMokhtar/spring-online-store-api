package com.fm.onlinestore.orders.controllers;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.fm.onlinestore.orders.dtos.CreateOrderRequest;
import com.fm.onlinestore.common.dtos.ErrorDto;
import com.fm.onlinestore.orders.dtos.OrderDto;
import com.fm.onlinestore.carts.exceptions.CartIsEmptyException;
import com.fm.onlinestore.carts.exceptions.CartNotFoundException;
import com.fm.onlinestore.orders.exceptions.OrderNotBelongsToUserException;
import com.fm.onlinestore.orders.exceptions.OrderNotFoundException;
import com.fm.onlinestore.users.exceptions.UserNotFoundException;
import com.fm.onlinestore.auth.services.AuthService;
import com.fm.onlinestore.orders.services.OrderService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@Tag(name = "Orders", description = "Operations related to orders")
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    @PostMapping("")
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody CreateOrderRequest request,
            UriComponentsBuilder uriBuilder) {

        var userId = authService.getCurrentUserId();

        var order = orderService.create(Objects.requireNonNull(request.getCartId()), userId);
        var location = uriBuilder.path("/orders/{orderId}").buildAndExpand(order.getId()).toUri();

        return ResponseEntity.created(location).body(order);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable @NonNull Long orderId) {
        var userId = authService.getCurrentUserId();

        var order = orderService.findByIdWithItems(orderId, userId);

        return ResponseEntity.ok(order);
    }

    @GetMapping("")
    public ResponseEntity<List<OrderDto>> getOrdersForUser() {
        var userId = authService.getCurrentUserId();

        var orders = orderService.findAllByUserIdWithItems(userId);

        return ResponseEntity.ok(orders);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorDto> handleOrderNotFoundException(OrderNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto("Order not found"));
    }

    @ExceptionHandler(OrderNotBelongsToUserException.class)
    public ResponseEntity<ErrorDto> handleOrderNotBelongsToUserException(OrderNotBelongsToUserException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorDto("Order does not belong to user"));
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<ErrorDto> handleCartNotFoundException(CartNotFoundException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDto("Cart not found"));
    }

    @ExceptionHandler(CartIsEmptyException.class)
    public ResponseEntity<ErrorDto> handleCartIsEmptyException(CartIsEmptyException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDto("Cart is empty"));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorDto> handleUserNotFoundException(UserNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto("User not found"));
    }

}
