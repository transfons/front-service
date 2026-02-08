package com.vibank.frontservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class WebClientsConfig {

    @Bean("authRestClient")
    public RestClient authRestClient(@Value("${services.auth.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }

    @Bean("clientProfileRestClient")
    RestClient clientProfileRestClient(RestClient.Builder builder,
                                       @Value("${services.client-profile.base-url}") String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .build();
    }

//    @Bean("clientProfileRestClient")
//    public RestClient clientProfileRestClient(@Value("${services.client-profile.base-url}") String baseUrl) {
//        return RestClient.builder().baseUrl(baseUrl).build();
//    }

    @Bean("coreBankingRestClient")
    public RestClient coreBankingRestClient(@Value("${services.core-banking.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}