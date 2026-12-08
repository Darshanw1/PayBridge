package com.paybridge.service;

import com.paybridge.dto.CreatePaymentRequest;
import com.paybridge.dto.PaymentResponse;
import com.paybridge.entity.Payment;
import com.paybridge.entity.PaymentStatus;
import com.paybridge.repository.PaymentRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {

        Payment payment = new Payment();

        payment.setMerchantOrderId(request.getMerchantOrderId());
        payment.setAmountInPaise(request.getAmountInPaise());
        payment.setCurrency(request.getCurrency());
        payment.setGateway(request.getGateway());
        payment.setDescription(request.getDescription());

        payment.setStatus(PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);

        return convertToResponse(savedPayment);

    }

    @Transactional(readOnly = true)
    public  PaymentResponse getPaymentByMerchantOrderId(String merchantOrderId) {

        Payment payment = paymentRepository
                .findByMerchantOrderId(merchantOrderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        return convertToResponse(payment);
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

        return response;
    }
}
