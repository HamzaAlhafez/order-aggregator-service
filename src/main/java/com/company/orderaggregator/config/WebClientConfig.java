package com.company.orderaggregator.config;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Configuration
public class WebClientConfig {
    @Bean
    public WebClient orderSystemWebClient(
            WebClient.Builder builder,
            @Value("${order-system.base-url}") String baseUrl
    ) {
        return builder
                .baseUrl(baseUrl)
                .filter((request, next) -> {
                    log.info("Order System request: {} {}", request.method(), request.url().getPath());
                    return next.exchange(request);
                })
                .build();
    }

}
