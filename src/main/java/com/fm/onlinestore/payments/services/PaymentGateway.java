package com.fm.onlinestore.payments.services;

import com.fm.onlinestore.orders.dtos.OrderDto;

public interface PaymentGateway {
    CheckoutSession createCheckoutSession(OrderDto order) throws Exception;

    PaymentGatewayWebhookEvent verifyAndParseWebhookEvent(PaymentGatewayVerifyWebhookEventRequest request);
}
