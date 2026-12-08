package com.fm.onlinestore.payments.services;

import lombok.Data;

@Data
public class PaymentGatewayVerifyWebhookEventRequest {
    private String payload;
    private String signature;
}
