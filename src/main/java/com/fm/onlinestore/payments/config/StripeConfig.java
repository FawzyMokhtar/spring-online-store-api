package com.fm.onlinestore.payments.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.stripe.Stripe;

import jakarta.annotation.PostConstruct;
import lombok.Data;

@Configuration
@Data
public class StripeConfig {
    @Value("${stripe.secretKey}")
    private String secretKey;

    @Value("${stripe.webhookSecretKey}")
    private String webhookSecretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }

    public String getWebhookSecretKey() {
        return webhookSecretKey;
    }
}
