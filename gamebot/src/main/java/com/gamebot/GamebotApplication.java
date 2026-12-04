
package com.gamebot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GamebotApplication {

	public static void main(String[] args) {
		SpringApplication.run(GamebotApplication.class, args);
	}
}

