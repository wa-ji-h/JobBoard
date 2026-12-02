package com.esprit.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;


@Configuration
@Profile("dynamic-class")
public class DynamicRouteConfig {

    @Bean
    public RouteLocator dynamicRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("candidat-dynamic", route -> route
                        .path("/candidats/**")
                        .uri("lb://candidat-service"))
                .route("job-dynamic", route -> route
                        .path("/jobs/**")
                        .uri("lb://job-service"))
                .build();
    }
}
