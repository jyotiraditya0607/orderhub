package com.orderhub.notification;

public record OrderNotifiedEvent(
        String orderId,
        String status,
        String correlationId,
        String notifiedAt) {
}