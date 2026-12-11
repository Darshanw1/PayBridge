
package com.paybridge.controller;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.paybridge.service.PaymentService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    @Value("${razorpay.webhook-secret:}")
    private String webhookSecret;

    @PostMapping("/razorpay")
    public ResponseEntity<String> handleRazorpayWebhook(
            @RequestBody String payload,
            @RequestHeader(
                    value = "X-Razorpay-Signature",
                    required = false
            ) String signature) {

        // Step 1: Verify webhook signature
        if (webhookSecret == null || webhookSecret.isBlank()) {
            return ResponseEntity.internalServerError()
                    .body("Webhook secret is not configured");
        }

        if (!isValidSignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid webhook signature");
        }

        try {
            // Step 2: Parse verified JSON payload
            JsonNode root = objectMapper.readTree(payload);

            String event = root.path("event").asText();

            JsonNode paymentEntity = root
                    .path("payload")
                    .path("payment")
                    .path("entity");

            String orderId = paymentEntity
                    .path("order_id").asText("");

            String paymentId = paymentEntity
                    .path("id").asText("");

            // Step 3: Process supported events
            if (!event.equals("payment.captured")
                    && !event.equals("payment.failed")) {

                return ResponseEntity.ok("Event ignored");
            }

            if (orderId.isBlank() || paymentId.isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Missing payment details");
            }

            paymentService.processWebhookEvent(
                    event,
                    orderId,
                    paymentId
            );

            return ResponseEntity.ok(
                    "Webhook processed successfully"
            );

        } catch (Exception exception) {

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR
            ).body("Webhook processing failed");
        }
    }

    private boolean isValidSignature(
            String payload,
            String signature) {

        try {
            if (signature == null ||
                    !signature.matches("[a-fA-F0-9]{64}")) {
                return false;
            }

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] expectedSignature = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            byte[] receivedSignature =
                    HexFormat.of().parseHex(signature);

            return MessageDigest.isEqual(
                    expectedSignature,
                    receivedSignature
            );

        } catch (Exception exception) {
            return false;
        }
    }
}
