package com.fm.onlinestore.orders.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.fm.onlinestore.orders.entities.Order;
import com.fm.onlinestore.orders.entities.OrderStatus;
import com.fm.onlinestore.orders.repositories.OrderRepository;

class OrderServiceTest {

    private final OrderRepository repository = mock(OrderRepository.class);
    private final OrderService service = new OrderService(repository, null, null, null);

    @Test
    void successfulRetryMarksAFailedOrderAsPaid() {
        var order = orderWithStatus(OrderStatus.FAILED);

        service.markAsPaid(1L);

        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void lateFailureDoesNotOverwriteAPaidOrder() {
        var order = orderWithStatus(OrderStatus.PAID);

        service.markAsFailed(1L);
        service.markAsPaid(1L);

        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    private Order orderWithStatus(OrderStatus status) {
        var order = new Order();
        order.setStatus(status);
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        return order;
    }
}
