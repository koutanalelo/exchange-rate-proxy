package com.learn.exchange_rate_proxy.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.learn.exchange_rate_proxy.model.ExchangeRate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;
    private final ElasticsearchService elasticsearchService;

    public KafkaConsumerService(ElasticsearchService elasticsearchService) {
        this.elasticsearchService = elasticsearchService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @KafkaListener(topics = "exchange-rates", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String message) {
        try {
            log.info("Message received from Kafka !");
            ExchangeRate exchangeRate = objectMapper.readValue(message, ExchangeRate.class);
            elasticsearchService.save(exchangeRate);
        } catch (Exception e) {
            log.error("Error consuming message: {}", e.getMessage());
        }
    }
}