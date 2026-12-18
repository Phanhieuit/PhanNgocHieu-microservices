package com.example.productservice.config;

public final class RabbitMQNames {
    private RabbitMQNames() { }
    public static final String EXCHANGE = "sales.events";
    public static final String DEAD_LETTER_EXCHANGE = "sales.dead-letter";
    public static final String RESERVATION_REQUEST_KEY = "inventory.reserve.requested";
    public static final String RESERVATION_RESULT_KEY = "inventory.reserve.result";
    public static final String INVENTORY_RESERVATION_QUEUE = "inventory.reservation.request";
    public static final String INVENTORY_RESERVATION_DEAD_LETTER_QUEUE = "inventory.reservation.request.dlq";
    public static final String INVENTORY_RESERVATION_DEAD_LETTER_KEY = "inventory.reserve.request.dead";
}
