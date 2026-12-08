package com.fm.onlinestore.payments.services;

import lombok.Data;

@Data
public class PaymentGatewayWebhookEvent {
    private boolean isVerified;
    private PaymentGatewayEventType eventType;
    private Long orderId;
}
