package com.example.printshop.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import org.slf4j.LoggerFactory;

@Service
public class ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);
    private static final Duration CACHE_TIME = Duration.ofHours(1);
    private static final Duration RETRY_TIME = Duration.ofMinutes(1);

    public record Rate(String base, String target, BigDecimal rate, LocalDate date) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FrankfurterResponse(String base, LocalDate date, Map<String, BigDecimal> rates) {
    }

    private final RestClient client;
    private Rate cached;
    private Instant nextLookup = Instant.EPOCH;

    public ExchangeRateService(@Value("${exchange.base-url:https://api.frankfurter.dev/v1}") String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public synchronized Optional<Rate> cadToUsd() {
        if (Instant.now().isBefore(nextLookup)) {
            return Optional.ofNullable(cached);
        }
        try {
            FrankfurterResponse response = client.get()
                    .uri("/latest?base=CAD&symbols=USD")
                    .retrieve()
                    .body(FrankfurterResponse.class);
            if (response != null && response.rates() != null && response.rates().containsKey("USD")) {
                cached = new Rate("CAD", "USD", response.rates().get("USD"), response.date());
                nextLookup = Instant.now().plus(CACHE_TIME);
            } else {
                nextLookup = Instant.now().plus(RETRY_TIME);
            }
        } catch (RestClientException e) {
            log.warn("Exchange rate lookup failed: {}", e.getMessage());
            nextLookup = Instant.now().plus(RETRY_TIME);
        }
        return Optional.ofNullable(cached);
    }
}