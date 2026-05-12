package com.I4C;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class I4CApplication {

	public static void main(String[] args) {
		SpringApplication.run(I4CApplication.class, args);
	}

}
