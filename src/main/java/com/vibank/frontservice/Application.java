package com.vibank.frontservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableFeignClients(basePackages = "com.vibank.frontservice.client")
public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}