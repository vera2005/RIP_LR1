package com.example.foreverrip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import com.example.foreverrip.repositories.Task_Repository;

@SpringBootApplication
public class ForeverripApplication {

	public static void main(String[] args) {
		SpringApplication.run(ForeverripApplication.class, args);
	}

	// Logger instance
	private static final Logger log = LoggerFactory.getLogger(ForeverripApplication.class);

	@Bean
    public CommandLineRunner demo(Task_Repository repository) {
        return (args) -> {
            // Output tasks test
            log.info("All tasks:");
            repository.findAll().forEach(c -> log.info(c.toString()));
        };
    }
}
