package com.diegopires.core_banking_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CoreBankingApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(CoreBankingApiApplication.class, args);
	}

}
