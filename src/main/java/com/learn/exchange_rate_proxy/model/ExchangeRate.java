package com.learn.exchange_rate_proxy.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ExchangeRate {
    private String baseCurrency;
    private Map<String, Object> rates;
    private LocalDateTime fetchedAt;
}