package com.esprit.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;


@Configuration
@Profile("static")
public class StaticRouteConfig {

    @Bean
    public RouteLocator staticRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("candidat-static", route -> route
                        .path("/candidats/**")
                        .uri("http://localhost:8081"))
                .route("job-static", route -> route
                        .path("/jobs/**")
                        .uri("http://localhost:8082"))
                .build();
    }
}
