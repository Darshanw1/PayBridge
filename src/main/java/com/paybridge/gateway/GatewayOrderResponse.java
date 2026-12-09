
package com.paybridge.gateway;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GatewayOrderResponse {

    private String gatewayOrderId;

    private String gateway;

    private String status;
}
