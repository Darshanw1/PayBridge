
package com.paybridge.gateway;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GatewayOrderRequest {

    private Long amountInPaise;

    private String currency;

    private String receipt;
}
