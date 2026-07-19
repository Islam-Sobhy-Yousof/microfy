package com.aladly.order.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(url = "${inventory.url}",name = "inventory-service")
public interface InventoryClient {


    @CircuitBreaker(name = "inventory",fallbackMethod = "fallbackStock")
    @Retry(name = "inventory")
//    @TimeLimiter(name = "inventory") : must be added when the datatype changes
    @GetMapping(value = "/api/inventory")
    boolean isInStock(@RequestParam String skuCode, @RequestParam Integer quantity);


    default boolean fallbackStock(String skuCode, Integer quantity,Throwable throwable) {
        return false;
    }
}
