package com.MigrantHealth.Backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {

		SpringApplication.run(BackendApplication.class, args);
		System.out.println("CLIENT_ID = " + System.getenv("ABDM_CLIENT_ID"));
		System.out.println("CLIENT_SECRET = " + System.getenv("ABDM_CLIENT_SECRET"));
	}

}
