package com.paybridge.service;

import com.paybridge.dto.CreatePaymentRequest;
import com.paybridge.dto.PaymentResponse;
import com.paybridge.dto.VerifyPaymentRequest;
import com.paybridge.entity.Payment;
import com.paybridge.entity.PaymentStatus;
import com.paybridge.entity.WebhookEvent;
import com.paybridge.repository.PaymentRepository;
import com.paybridge.repository.WebhookEventRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.paybridge.gateway.PaymentGateway;
import com.paybridge.gateway.GatewayOrderRequest;
import com.paybridge.gateway.GatewayOrderResponse;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentGateway paymentGateway;
    private final PaymentRepository paymentRepository;
    private final WebhookEventRepository webhookEventRepository;


    public PaymentResponse createPayment(CreatePaymentRequest request) {

        // 1. Check supported gateway
        if (!"RAZORPAY".equalsIgnoreCase(request.getGateway())) {
            throw new IllegalArgumentException(
                    "Unsupported payment gateway: " + request.getGateway()
            );
        }

        // 2. Create local Payment entity
        Payment payment = new Payment();

        payment.setMerchantOrderId(request.getMerchantOrderId());
        payment.setAmountInPaise(request.getAmountInPaise());
        payment.setCurrency(request.getCurrency());
        payment.setGateway("RAZORPAY");
        payment.setDescription(request.getDescription());
        payment.setStatus(PaymentStatus.PENDING);

        // 3. Save local payment first
        Payment savedPayment = paymentRepository.save(payment);

        // 4. Create a unique Razorpay receipt (max 40 characters)
        String receipt = "PB-" + savedPayment.getId();

        // 5. Prepare Razorpay order request
        GatewayOrderRequest gatewayRequest =
                new GatewayOrderRequest(
                        savedPayment.getAmountInPaise(),
                        savedPayment.getCurrency(),
                        receipt
                );

        // 6. Create order with Razorpay
        GatewayOrderResponse gatewayResponse =
                paymentGateway.createOrder(gatewayRequest);

        // 7. Store Razorpay Order ID
        savedPayment.setGatewayOrderId(
                gatewayResponse.getGatewayOrderId()
        );

        // 8. Update local payment record
        Payment updatedPayment = paymentRepository.save(savedPayment);

        // 9. Return API response
        return convertToResponse(updatedPayment);
    }

    @Transactional
    public PaymentResponse verifyPayment(VerifyPaymentRequest request) {

        Payment payment = paymentRepository
                .findByMerchantOrderId(request.getMerchantOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!request.getRazorpayOrderId().equals(payment.getGatewayOrderId())) {
            throw new IllegalArgumentException("Razorpay Order Id mismatch");
        }

        Boolean isValid = paymentGateway.verifyPayment(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );

        if (!Boolean.TRUE.equals(isValid)) {
            throw new IllegalArgumentException("Invalid Razorpay payment signature");
        }

        payment.setStatus(PaymentStatus.SUCCESS);

        Payment updatedPayment = paymentRepository.save(payment);

        return convertToResponse(updatedPayment);
    }


    @Transactional(readOnly = true)
    public  PaymentResponse getPaymentByMerchantOrderId(String merchantOrderId) {

        Payment payment = paymentRepository
                .findByMerchantOrderId(merchantOrderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        return convertToResponse(payment);
    }


    @Transactional
    public void processWebhookEvent(
            String eventId,
            String event,
            String razorpayOrderId,
            String razorpayPaymentId) {

        // 1. Check whether this event was already processed
        if (webhookEventRepository.existsByEventId(eventId)) {
            System.out.println("Duplicate webhook ignored: " + eventId);
            return;
        }

        // 2. Find corresponding payment
        Payment payment = paymentRepository
                .findByGatewayOrderId(razorpayOrderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        // 3. Store the unique webhook event
        WebhookEvent webhookEvent = new WebhookEvent();

        webhookEvent.setEventId(eventId);
        webhookEvent.setEventType(event);

        webhookEventRepository.save(webhookEvent);

        // 4. Never downgrade a successful payment
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        // 5. Update payment status
        if ("payment.captured".equals(event)) {

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setGatewayPaymentId(razorpayPaymentId);

        } else if ("payment.failed".equals(event)) {

            payment.setStatus(PaymentStatus.FAILED);
            payment.setGatewayPaymentId(razorpayPaymentId);

        } else {
            return;
        }

        // 6. Save updated payment
        paymentRepository.save(payment);
    }


    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private PaymentResponse convertToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());

        response.setMerchantOrderId(payment.getMerchantOrderId());

        response.setAmountInPaise(payment.getAmountInPaise());

        response.setCurrency(payment.getCurrency());

        response.setStatus(payment.getStatus());

        response.setGateway(payment.getGateway());

        response.setGatewayPaymentId(payment.getGatewayPaymentId());

        response.setDescription(payment.getDescription());

        response.setCreatedAt(payment.getCreatedDate());

        response.setGatewayOrderId(payment.getGatewayOrderId());

        return response;
    }
}
