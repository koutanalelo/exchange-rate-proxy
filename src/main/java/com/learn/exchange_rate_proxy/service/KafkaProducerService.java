package com.learn.exchange_rate_proxy.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.learn.exchange_rate_proxy.model.ExchangeRate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaProducerService {

    private static final String TOPIC = "exchange-rates";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public void publish(ExchangeRate exchangeRate) {
        try {
            String message = objectMapper.writeValueAsString(exchangeRate);
            kafkaTemplate.send(TOPIC, message);
            log.info("Message published to topic {}", TOPIC);
        } catch (Exception e) {
            log.error("Error publishing to Kafka: {}", e.getMessage());
        }
    }
}