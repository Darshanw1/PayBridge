
package com.paybridge.controller;

import com.paybridge.dto.CreatePaymentRequest;
import com.paybridge.dto.PaymentResponse;
import com.paybridge.dto.VerifyPaymentRequest;
import com.paybridge.entity.Payment;
import com.paybridge.service.PaymentService;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // Create Payment API
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody CreatePaymentRequest request) {

        PaymentResponse response =
                paymentService.createPayment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request) {

        PaymentResponse response =
                paymentService.verifyPayment(request);

        return ResponseEntity.ok(response);
    }


    // Get Payment API
    @GetMapping("/{merchantOrderId}")
    public ResponseEntity<PaymentResponse> getPayment(
            @PathVariable String merchantOrderId) {

        PaymentResponse response =
                paymentService.getPaymentByMerchantOrderId(merchantOrderId);

        return ResponseEntity.ok(response);
    }

    //Get all payment api
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        List<PaymentResponse> payments = paymentService.getAllPayments();

        return ResponseEntity.ok(payments);
    }
}
