
package com.paybridge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePaymentRequest {

    @NotBlank(message = "Merchant order ID is required")
    @Size(max = 100, message = "Merchant order ID cannot exceed 100 characters")
    private String merchantOrderId;

    @NotNull(message = "Payment amount is required")
    @Positive(message = "Payment amount must be greater than zero")
    private Long amountInPaise;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must contain exactly 3 characters")
    private String currency = "INR";

    @NotBlank(message = "Payment gateway is required")
    private String gateway;

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;
}
