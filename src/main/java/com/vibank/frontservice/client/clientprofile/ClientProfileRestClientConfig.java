//package com.vibank.frontservice.client.clientprofile;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.client.RestClient;
//
//@Configuration
//public class ClientProfileRestClientConfig {
//
//    @Bean
//    RestClient clientProfileRestClient(RestClient.Builder builder,
//                                       @Value("${services.client-profile.url}") String baseUrl) {
//        return builder
//                .baseUrl(baseUrl)
//                .build();
//    }
//}