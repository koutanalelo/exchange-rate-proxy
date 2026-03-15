package com.learn.exchange_rate_proxy.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learn.exchange_rate_proxy.model.ExchangeRate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class ElasticsearchService {

    private static final String ES_URL = "http://localhost:9200/exchange-rates/_doc";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void save(ExchangeRate exchangeRate) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            Map<String, Object> doc = new HashMap<>();
            doc.put("baseCurrency", exchangeRate.getBaseCurrency());
            doc.put("rates", exchangeRate.getRates());
            doc.put("fetchedAt", exchangeRate.getFetchedAt().toString());
            
            String body = objectMapper.writeValueAsString(doc);
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            
            restTemplate.postForObject(ES_URL, entity, String.class);
            log.info("Exchange rate saved to Elasticsearch !");
        } catch (Exception e) {
            log.error("Error saving to Elasticsearch: {}", e.getMessage());
        }
    }
}