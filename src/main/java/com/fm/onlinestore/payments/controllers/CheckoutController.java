package com.fm.onlinestore.payments.controllers;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.fm.onlinestore.auth.services.AuthService;
import com.fm.onlinestore.common.dtos.ErrorDto;
import com.fm.onlinestore.orders.exceptions.OrderNotBelongsToUserException;
import com.fm.onlinestore.orders.exceptions.OrderNotFoundException;
import com.fm.onlinestore.orders.exceptions.OrderNotPendingException;
import com.fm.onlinestore.payments.dtos.CheckoutRequest;
import com.fm.onlinestore.payments.dtos.CheckoutResponse;
import com.fm.onlinestore.payments.exceptions.PaymentGatewayException;
import com.fm.onlinestore.payments.services.CheckoutService;
import com.fm.onlinestore.payments.services.PaymentGatewayVerifyWebhookEventRequest;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@Slf4j
@RestController
@Tag(name = "Checkout", description = "Operations related to checkout process")
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final AuthService authService;

    @PostMapping("")
    public ResponseEntity<CheckoutResponse> checkout(@Valid @RequestBody CheckoutRequest request,
            UriComponentsBuilder uriBuilder) throws Exception {

        var userId = authService.getCurrentUserId();

        var checkoutResponse = checkoutService.checkout(Objects.requireNonNull(request.getOrderId()), userId);

        return ResponseEntity.ok(checkoutResponse);
    }

    @PostMapping("/webhook/stripe")
    public ResponseEntity<Void> handleStripeWebhook(@RequestHeader("Stripe-Signature") String signatureHeader,
            @RequestBody String payload) {

        var request = new PaymentGatewayVerifyWebhookEventRequest();
        request.setPayload(payload);
        request.setSignature(signatureHeader);

        try {
            if (!checkoutService.handleWebhookEvent(request)) {
                log.warn("Rejected a Stripe webhook with an invalid signature");
                return ResponseEntity.badRequest().build();
            }

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            // A non-2xx response makes Stripe retry later.
            log.error("Could not process a Stripe webhook", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorDto> handleOrderNotFoundException(OrderNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto("Order not found"));
    }

    @ExceptionHandler(OrderNotBelongsToUserException.class)
    public ResponseEntity<ErrorDto> handleOrderNotBelongsToUserException(OrderNotBelongsToUserException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorDto("Order does not belong to user"));
    }

    @ExceptionHandler(OrderNotPendingException.class)
    public ResponseEntity<ErrorDto> handleOrderNotPendingException(OrderNotPendingException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDto("Order is not pending"));
    }

    @ExceptionHandler(PaymentGatewayException.class)
    public ResponseEntity<ErrorDto> handlePaymentGatewayException(PaymentGatewayException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorDto("Error processing payment"));
    }

}
