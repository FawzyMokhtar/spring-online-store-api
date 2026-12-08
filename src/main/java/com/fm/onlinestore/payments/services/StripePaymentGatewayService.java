package com.fm.onlinestore.payments.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.fm.onlinestore.orders.dtos.OrderDto;
import com.fm.onlinestore.payments.config.StripeConfig;
import com.fm.onlinestore.payments.config.WebAppConfig;
import com.fm.onlinestore.payments.exceptions.PaymentGatewayException;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class StripePaymentGatewayService implements PaymentGateway {
    private final StripeConfig stripeConfig;
    private final WebAppConfig webAppConfig;

    @Override
    public CheckoutSession createCheckoutSession(OrderDto order) {

        try {
            var builder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(webAppConfig.getPaymentSuccessPageUrl() + "?orderId=" + order.getId())
                    .setCancelUrl(webAppConfig.getPaymentCancelPageUrl() + "?orderId=" + order.getId())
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
            log.error("Could not create a Checkout session for order {}", order.getId(), e);
            throw new PaymentGatewayException();
        }
    }

    @Override
    public PaymentGatewayWebhookEvent verifyAndParseWebhookEvent(PaymentGatewayVerifyWebhookEventRequest request) {
        var result = new PaymentGatewayWebhookEvent();

        try {
            var event = Webhook.constructEvent(request.getPayload(), request.getSignature(),
                    stripeConfig.getWebhookSecretKey());

            result.setVerified(true);
            result.setEventType(PaymentGatewayEventType.OTHER);

            var eventType = switch (event.getType()) {
                case "payment_intent.succeeded" -> PaymentGatewayEventType.PAYMENT_SUCCEEDED;
                case "payment_intent.payment_failed" -> PaymentGatewayEventType.PAYMENT_FAILED;
                default -> PaymentGatewayEventType.OTHER;
            };

            if (eventType != PaymentGatewayEventType.OTHER) {
                var orderId = ((PaymentIntent) deserialize(event)).getMetadata().get("orderId");

                // Payments created outside this app have no order to update.
                if (orderId != null) {
                    result.setEventType(eventType);
                    result.setOrderId(Long.valueOf(orderId));
                }
            }
        } catch (SignatureVerificationException e) {
            result.setVerified(false);
        }

        return result;
    }

    // getObject() is empty when the event's API version differs from the SDK's.
    private StripeObject deserialize(Event event) {
        var deserializer = event.getDataObjectDeserializer();

        return deserializer.getObject().orElseGet(() -> {
            try {
                return deserializer.deserializeUnsafe();
            } catch (EventDataObjectDeserializationException e) {
                throw new IllegalStateException("Cannot read Stripe event " + event.getId(), e);
            }
        });
    }
}
