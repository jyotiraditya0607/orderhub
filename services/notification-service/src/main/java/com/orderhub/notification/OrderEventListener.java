package com.orderhub.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;

@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public OrderEventListener(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "orders.created")
    public void onOrderCreated(String message) {
        OrderCreatedEvent event = mapper.readValue(message, OrderCreatedEvent.class);

        // put the correlation ID from the message into the logging context
        MDC.put("correlationId", event.correlationId() != null ? event.correlationId() : "none");
        try {
            log.info("Received orders.created for {}", event.orderId());

            // test hook: emails ending in @fail.test always fail, so we can see the DLT working
            if (event.customerEmail() != null && event.customerEmail().endsWith("@fail.test")) {
                throw new IllegalStateException("Simulated email failure for " + event.orderId());
            }

            // in a real system you would call an email service (e.g. AWS SES) here
            log.info("EMAIL SENT to {} for order {}", event.customerEmail(), event.orderId());

            OrderNotifiedEvent notified = new OrderNotifiedEvent(
                    event.orderId(), "CONFIRMED", event.correlationId(), Instant.now().toString());

            kafka.send("orders.notified", event.orderId(), mapper.writeValueAsString(notified));
            log.info("Published orders.notified for {}", event.orderId());
        } finally {
            MDC.remove("correlationId");
        }
    }
}