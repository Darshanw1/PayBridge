
package com.paybridge.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    @PostMapping("/razorpay")
    public ResponseEntity<String> handleRazorpayWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature")
            String signature) {

        System.out.println("Razorpay webhook received!");

        System.out.println("Payload: " + payload);

        System.out.println("Signature: " + signature);

        return ResponseEntity.ok("Webhook received");
    }
}
