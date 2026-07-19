package com.aladly.gatway.routes;

import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;


@Configuration
public class Routes {



    @Bean
    public RouterFunction<ServerResponse> productServiceRoute(){
        return route("product_service")
                .route(RequestPredicates.path("/api/products/**"), HandlerFunctions.http())
                .filter(CircuitBreakerFilterFunctions.circuitBreaker (
                        "productServiceRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")
                ))
                .before(BeforeFilterFunctions.uri("http://localhost:8080"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderServiceRoute(){
        return route("order_service")
                .route(RequestPredicates.path("/api/orders/**"), HandlerFunctions.http())
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "orderServiceRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")
                ))
                .before(BeforeFilterFunctions.uri("http://localhost:8081"))
                .build();
    }
    @Bean
    public RouterFunction<ServerResponse> inventoryServiceRoute(){
        return route("inventory_service")
                .route(RequestPredicates.path("/api/inventory"), HandlerFunctions.http())
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "inventoryServiceRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")
                ))
                .before(BeforeFilterFunctions.uri("http://localhost:8082"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> productDocsRoute() {
        return route("product_docs")
                .route(RequestPredicates.path("/aggregate/product-service/api-docs"), HandlerFunctions.http())
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "productDocsRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")
                ))
                .before(BeforeFilterFunctions.rewritePath(
                        "/aggregate/product-service/api-docs",
                        "/api-docs"))
                .before(BeforeFilterFunctions.uri("http://localhost:8080"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderDocsRoute() {
        return route("order_docs")
                .route(RequestPredicates.path("/aggregate/order-service/api-docs"), HandlerFunctions.http())
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "orderDocsRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")
                ))
                .before(BeforeFilterFunctions.rewritePath(
                        "/aggregate/order-service/api-docs",
                        "/api-docs"))
                .before(BeforeFilterFunctions.uri("http://localhost:8081"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryDocsRoute() {
        return route("inventory_docs")
                .route(RequestPredicates.path("/aggregate/inventory-service/api-docs"), HandlerFunctions.http())
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "inventoryDocsRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")
                ))
                .before(BeforeFilterFunctions.rewritePath(
                        "/aggregate/inventory-service/api-docs",
                        "/api-docs"))
                .before(BeforeFilterFunctions.uri("http://localhost:8082"))
                .build();
    }
    @Bean
    public RouterFunction<ServerResponse> fallbackRoute() {
        return route("fallbackRoute")
                .route(
                        RequestPredicates.path("/fallBackRoute"),
                        request -> ServerResponse
                                .status(HttpStatus.SERVICE_UNAVAILABLE)
                                .body("Service Unavailable, please try again later"))
                .build();
    }
}