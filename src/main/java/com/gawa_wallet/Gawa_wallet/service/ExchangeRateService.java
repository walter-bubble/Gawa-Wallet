package com.gawa_wallet.Gawa_wallet.service;

import com.gawa_wallet.Gawa_wallet.dto.response.ExchangeRateApiResponse;
import com.walter.toolkit.security_starter.exception.ApiException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class ExchangeRateService {
    private final RestClient restClient;
    private final AtomicReference<BigDecimal> cachedUsdTokesRate;

    public ExchangeRateService(
            @Value("${app.currency.api-url:https://open.er-api.com/v6/latest/USD}") String apiUrl,
            @Value("${app.currency.fallback-usd-to-kes-rate:129.00}") BigDecimal fallbackRate
    ){
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .requestFactory(factory)
                .build();

        this.cachedUsdTokesRate = new AtomicReference<>(fallbackRate.setScale(4, RoundingMode.HALF_EVEN));
    }

    @PostConstruct
    public void init(){
        refreshRate();
    }
    @Scheduled(fixedRateString = "${app.currency.refresh-interval-ms:21600000}")
    public void refreshRate(){
        try{
            ExchangeRateApiResponse response = restClient.get()
                    .retrieve()
                    .body(ExchangeRateApiResponse.class);
            if(response!=null && "success".equalsIgnoreCase(response.result())
            && response.rates()!=null && response.rates().containsKey("KES")){
                BigDecimal liveRate = response.rates().get("KES");
                if(liveRate !=null && liveRate.compareTo(BigDecimal.ZERO)>0){
                    cachedUsdTokesRate.set(liveRate.setScale(4,RoundingMode.HALF_EVEN));
                    log.info("Updated live USD to KES exchange rate: {}",cachedUsdTokesRate.get());
                    return;
                }
            }
            log.warn("Exchange rate API returned unexpected payload; Keeping cached rate: {}",cachedUsdTokesRate.get());
        }catch (Exception e){
            log.warn("Failed to fetch live USD to KES rate ({});using cached/fallback rate: {}",
                    e.getMessage(),cachedUsdTokesRate.get());
        }
    }
    public BigDecimal getUsdTokesRate(){
        return cachedUsdTokesRate.get();
    }
    public BigDecimal convertToUsd(BigDecimal kesAmount){
        if(kesAmount == null || kesAmount.compareTo(BigDecimal.ZERO)<0){
            throw new ApiException(HttpStatus.BAD_REQUEST,"ERR_INVALID_AMOUNT","Amount cannot be negative");
        }
        return kesAmount.divide(cachedUsdTokesRate.get(),2,RoundingMode.HALF_EVEN);
    }
    public BigDecimal convertUsdTokesRate(BigDecimal usdAmount){
        if(usdAmount == null || usdAmount.compareTo(BigDecimal.ZERO)<0){
            throw new ApiException(HttpStatus.BAD_REQUEST,"ERR_INVALID_AMOUNT","Amount cannot be negative");
        }
        return usdAmount.multiply(cachedUsdTokesRate.get()).setScale(2,RoundingMode.HALF_EVEN);
    }
}
