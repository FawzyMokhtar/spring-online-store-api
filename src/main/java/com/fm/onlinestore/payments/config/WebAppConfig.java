package com.fm.onlinestore.payments.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "web-app")
@Data
public class WebAppConfig {
    private String url;
    private String paymentSuccessPageRoute;
    private String paymentCancelPageRoute;

    public String getPaymentSuccessPageUrl() {
        return url + "/" + paymentSuccessPageRoute;
    }

    public String getPaymentCancelPageUrl() {
        return url + "/" + paymentCancelPageRoute;
    }
}
