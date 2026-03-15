package com.learn.exchange_rate_proxy.service;

import com.learn.exchange_rate_proxy.model.ExchangeRate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@Slf4j
public class ExchangeRateService {

    @Value("${exchange.rate.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final KafkaProducerService kafkaProducerService;

    public ExchangeRateService(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

    @Scheduled(fixedRateString = "${exchange.rate.fetch.interval}")
    public void fetchAndPublish() {
        try {
            log.info("Fetching exchange rates from API...");
            Map response = restTemplate.getForObject(apiUrl, Map.class);
            
            ExchangeRate exchangeRate = new ExchangeRate();
            exchangeRate.setBaseCurrency("USD");
            exchangeRate.setRates((Map<String, Object>) response.get("rates"));
            exchangeRate.setFetchedAt(LocalDateTime.now());
            
            kafkaProducerService.publish(exchangeRate);
            log.info("Exchange rates published to Kafka !");
        } catch (Exception e) {
            log.error("Error fetching exchange rates: {}", e.getMessage());
        }
    }
}