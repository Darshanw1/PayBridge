
package com.paybridge.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class RazorpayGateway implements PaymentGateway {

    private final RestClient restClient;
    private final String keyId;
    private final String keySecret;

    public RazorpayGateway(
            RestClient.Builder builder,
            @Value("${razorpay.key-id:}") String keyId,
            @Value("${razorpay.key-secret:}") String keySecret) {

        this.restClient = builder
                .baseUrl("https://api.razorpay.com")
                .build();

        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    @Override
    public GatewayOrderResponse createOrder(
            GatewayOrderRequest request) {

        // Check Razorpay credentials
        if (keyId.isBlank() || keySecret.isBlank()) {
            throw new IllegalStateException(
                    "Razorpay credentials are not configured"
            );
        }

        // Prepare request body
        Map<String, Object> requestBody = Map.of(
                "amount", request.getAmountInPaise(),
                "currency", request.getCurrency(),
                "receipt", request.getReceipt()
        );

        // Send request to Razorpay
        Map<String, Object> response = restClient.post()
                .uri("/v1/orders")
                .headers(headers ->
                        headers.setBasicAuth(keyId, keySecret))
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        // Validate response
        if (response == null
                || response.get("id") == null
                || response.get("status") == null) {

            throw new IllegalStateException(
                    "Invalid response received from Razorpay"
            );
        }

        String orderId = response.get("id").toString();
        String status = response.get("status").toString();

        // Convert response into our DTO
        return new GatewayOrderResponse(
                orderId,
                "RAZORPAY",
                status
        );
    }

    @Override
    public Boolean verifyPayment(
            String orderId,
            String paymentId,
            String signature) {

        throw new UnsupportedOperationException(
                "Payment verification is not implemented yet"
        );
    }
}
