package com.example.gateway;


import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutes {

    @Bean
    public RouteLocator staticRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("candidat", r -> r.path("/mic1/**")
                        .uri("http://localhost:8081"))
                .route("job", r -> r.path("/api/jobs/**")
                        .uri("http://localhost:8082"))
                .route("canditature", r -> r.path("/mic3/**")
                        .uri("http://localhost:8085"))
                .route("meeting", r -> r.path("/api/meetings/**")
                        .uri("http://localhost:8083"))
                .route("notification", r -> r.path("/notification/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8084"))
                .build();
    }
}