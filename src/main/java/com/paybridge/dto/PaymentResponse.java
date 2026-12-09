
package com.paybridge.dto;

import com.paybridge.entity.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class PaymentResponse {

    private Long paymentId;

    private String merchantOrderId;

    private Long amountInPaise;

    private String currency;

    private PaymentStatus status;

    private String gateway;

    private String gatewayPaymentId;

    private String description;

    private Instant createdAt;

    private String gatewayOrderId;
}
