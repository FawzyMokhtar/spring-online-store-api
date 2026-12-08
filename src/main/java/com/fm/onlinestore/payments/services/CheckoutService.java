package com.fm.onlinestore.payments.services;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.fm.onlinestore.orders.services.OrderService;
import com.fm.onlinestore.payments.dtos.CheckoutResponse;
import com.fm.onlinestore.orders.entities.OrderStatus;
import com.fm.onlinestore.orders.exceptions.OrderNotPendingException;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class CheckoutService {

    @Value("${webApp.url}/${webApp.paymentSuccessPageRoute}")
    private String paymentSuccessPageUrl;

    @Value("${webApp.url}/${webApp.paymentCancelPageRoute}")
    private String paymentCancelPageUrl;

    private final PaymentGateway paymentGateway;
    private final OrderService orderService;

    public CheckoutResponse checkout(@NonNull Long orderId, @NonNull Long userId) throws Exception {
        var order = orderService.findByIdWithItems(orderId, userId);

        if (!order.getStatus().equals(OrderStatus.PENDING.name())) {
            throw new OrderNotPendingException();
        }

        var session = paymentGateway.createCheckoutSession(order);

        CheckoutResponse response = new CheckoutResponse();
        response.setOrderId(orderId);
        response.setCheckoutUrl(session.getCheckoutUrl());

        return response;
    }

    public void handleWebhookEvent(PaymentGatewayVerifyWebhookEventRequest request) throws Exception {
        var event = paymentGateway.verifyAndParseWebhookEvent(request);

        if (event.isVerified()) {

            switch (event.getEventType()) {
                case PAYMENT_SUCCEEDED -> {
                    var orderId = Objects.requireNonNull(event.getOrderId());
                    orderService.markAsPaid(orderId);
                }

                case PAYMENT_FAILED -> {
                    var orderId = Objects.requireNonNull(event.getOrderId());
                    orderService.markAsFailed(orderId);
                }

                default -> {
                    // Handle other event types if necessary
                }
            }
        }
    }

}
