package com.orderhub.notification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderCreatedEvent(
        String orderId,
        String customerEmail,
        String productCode,
        Integer quantity,
        BigDecimal totalAmount,
        String correlationId) {
}