package com.fm.onlinestore.payments.config;

import java.net.URI;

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

    // Scheme, host and port only, which is how browsers send the Origin header.
    public String getOrigin() {
        var uri = URI.create(url);
        return uri.getScheme() + "://" + uri.getAuthority();
    }

    public String getPaymentSuccessPageUrl() {
        return url + "/" + paymentSuccessPageRoute;
    }

    public String getPaymentCancelPageUrl() {
        return url + "/" + paymentCancelPageRoute;
    }
}
