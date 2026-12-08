package com.fm.onlinestore.payments.services;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fm.onlinestore.payments.config.StripeConfig;
import com.fm.onlinestore.orders.dtos.OrderDto;
import com.fm.onlinestore.payments.exceptions.PaymentGatewayException;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class StripePaymentGatewayService implements PaymentGateway {
    @Value("${webApp.url}/${webApp.paymentSuccessPageRoute}")
    private String paymentSuccessPageUrl;

    @Value("${webApp.url}/${webApp.paymentCancelPageRoute}")
    private String paymentCancelPageUrl;

    private final StripeConfig stripeConfig;

    @Override
    public CheckoutSession createCheckoutSession(OrderDto order) {

        try {
            var builder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(paymentSuccessPageUrl + "?orderId=" + order.getId())
                    .setCancelUrl(paymentCancelPageUrl + "?orderId=" + order.getId())
                    .putMetadata("orderId", order.getId().toString())
                    .setPaymentIntentData(
                            SessionCreateParams.PaymentIntentData.builder()
                                    .putMetadata("orderId", order.getId().toString())
                                    .build());

            order.getItems().forEach(item -> {
                builder.addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(item.getQuantity().longValue())
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("usd")
                                                // Stripe expects the unit amount in the smallest currency unit (cents
                                                // for
                                                // USD)
                                                .setUnitAmountDecimal(item.getPrice().multiply(BigDecimal.valueOf(100)))
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(item.getProduct().getName())
                                                                .build())
                                                .build())
                                .build());
            });

            var session = Session.create(builder.build());

            CheckoutSession checkoutSession = new CheckoutSession();
            checkoutSession.setCheckoutUrl(session.getUrl());
            return checkoutSession;
        } catch (StripeException e) {
            throw new PaymentGatewayException();
        }
    }

    public PaymentGatewayWebhookEvent verifyAndParseWebhookEvent(PaymentGatewayVerifyWebhookEventRequest request) {
        var result = new PaymentGatewayWebhookEvent();

        try {
            var event = Webhook.constructEvent(request.getPayload(), request.getSignature(),
                    stripeConfig.getWebhookSecretKey());

            var stripeObject = event.getDataObjectDeserializer().getObject().orElseThrow();

            switch (event.getType()) {
                case "payment_intent.succeeded" -> {

                    var paymentIntent = (PaymentIntent) stripeObject;
                    var orderId = extractOrderId(paymentIntent);

                    result.setVerified(true);
                    result.setEventType(PaymentGatewayEventType.PAYMENT_SUCCEEDED);
                    result.setOrderId(orderId);
                    break;
                }

                case "payment_intent.payment_failed" -> {
                    var paymentIntent = (PaymentIntent) stripeObject;
                    var orderId = extractOrderId(paymentIntent);

                    result.setVerified(true);
                    result.setEventType(PaymentGatewayEventType.PAYMENT_FAILED);
                    result.setOrderId(orderId);
                    break;
                }

                default -> {
                    result.setVerified(true);
                    result.setEventType(PaymentGatewayEventType.OTHER);
                    break;
                }
            }
        } catch (com.stripe.exception.SignatureVerificationException e) {
            result.setVerified(false);
        }

        return result;
    }

    private Long extractOrderId(PaymentIntent paymentIntent) {
        return Long.valueOf(paymentIntent.getMetadata().get("orderId")).longValue();
    }
}
