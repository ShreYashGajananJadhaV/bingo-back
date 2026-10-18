package com.example.bingo_back;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.CrossOrigin;

@SpringBootApplication
@EnableScheduling
@CrossOrigin(origins = "https://shreyashgajananjadhav.github.io")
public class BingoBackApplication {

	public static void main(String[] args) {
		System.out.println("Running on Java version: " + System.getProperty("java.version"));

		SpringApplication.run(BingoBackApplication.class, args);
	}

}
