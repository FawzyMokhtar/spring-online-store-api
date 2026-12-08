package com.fm.onlinestore.orders.services;

import java.util.List;
import java.util.UUID;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fm.onlinestore.orders.dtos.OrderDto;
import com.fm.onlinestore.orders.entities.Order;
import com.fm.onlinestore.orders.entities.OrderStatus;
import com.fm.onlinestore.carts.exceptions.CartIsEmptyException;
import com.fm.onlinestore.carts.exceptions.CartNotFoundException;
import com.fm.onlinestore.orders.exceptions.OrderNotFoundException;
import com.fm.onlinestore.orders.exceptions.OrderNotPendingException;
import com.fm.onlinestore.users.exceptions.UserNotFoundException;
import com.fm.onlinestore.orders.mappers.OrderMapper;
import com.fm.onlinestore.carts.repositories.CartRepository;
import com.fm.onlinestore.orders.repositories.OrderRepository;
import com.fm.onlinestore.users.repositories.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final OrderMapper orderMapper;
    private final UserRepository userRepository;

    @Transactional
    public OrderDto create(@NonNull UUID cartId, @NonNull Long userId) {
        var cart = cartRepository.findByIdWithItems(cartId)
                .orElseThrow(() -> new CartNotFoundException());

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException());

        if (cart.isEmpty()) {
            throw new CartIsEmptyException();
        }

        var order = new Order();
        order.setTotal(cart.getTotalPrice());
        order.setStatus(OrderStatus.PENDING);
        order.setUser(user);

        cart.getItems().forEach(i -> order.addItem(i.getProduct(), i.getQuantity()));

        orderRepository.save(order);
        cart.clear();

        return orderMapper.toDto(order);
    }

    @Transactional
    public OrderDto findByIdWithItems(@NonNull Long orderId) {
        var order = orderRepository.findByIdWithItems(orderId).orElseThrow(() -> new OrderNotFoundException());

        return orderMapper.toDto(order);
    }

    @Transactional
    public OrderDto findByIdWithItems(@NonNull Long orderId, @NonNull Long userId) {
        var order = orderRepository.findByIdWithItems(orderId).orElseThrow(() -> new OrderNotFoundException());

        if (!order.isPlacedByUser(userId)) {
            throw new OrderNotFoundException();
        }

        return orderMapper.toDto(order);
    }

    @Transactional
    public List<OrderDto> findAllByUserIdWithItems(@NonNull Long userId) {
        var orders = orderRepository.findAllByUserIdWithItems(userId);
        return orderMapper.toDto(orders);
    }

    @Transactional
    public void markAsPaid(@NonNull Long orderId) {
        var order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException());

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderNotPendingException();
        }

        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);
    }

    @Transactional
    public void markAsFailed(@NonNull Long orderId) {
        var order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException());

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderNotPendingException();
        }

        order.setStatus(OrderStatus.FAILED);
        orderRepository.save(order);
    }

}
