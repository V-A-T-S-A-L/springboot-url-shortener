package com.example.edralabs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EdralabsApplication {

	public static void main(String[] args) {
		SpringApplication.run(EdralabsApplication.class, args);
	}

}
