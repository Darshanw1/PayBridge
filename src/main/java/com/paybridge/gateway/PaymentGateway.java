package com.paybridge.gateway;

public interface PaymentGateway {

    GatewayOrderResponse createOrder(
            GatewayOrderRequest request
    );

    Boolean verifyPayment(
            String orderId,
            String paymentId,
            String signature
    );
}
