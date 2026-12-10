
package com.paybridge.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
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

        try {
            // 1. Validate incoming values
            if (orderId == null || orderId.isBlank()
                    || paymentId == null || paymentId.isBlank()
                    || signature == null || signature.isBlank()) {
                return false;
            }

            // 2. Prepare the message
            String message = orderId + "|" + paymentId;

            // 3. Create HMAC SHA256
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    keySecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            // 4. Generate expected signature
            byte[] hash = mac.doFinal(
                    message.getBytes(StandardCharsets.UTF_8)
            );

            // 5. Convert hash into hexadecimal
            StringBuilder expectedSignature = new StringBuilder();

            for (byte b : hash) {
                expectedSignature.append(
                        String.format("%02x", b & 0xff)
                );
            }

            // 6. Compare signatures safely
            return MessageDigest.isEqual(
                    expectedSignature.toString()
                            .getBytes(StandardCharsets.US_ASCII),
                    signature.getBytes(StandardCharsets.US_ASCII)
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Payment signature verification failed", e
            );
        }
    }

}
