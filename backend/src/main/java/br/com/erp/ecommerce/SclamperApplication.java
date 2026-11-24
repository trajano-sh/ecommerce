package br.com.erp.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SclamperApplication {

	public static void main(String[] args) {
		SpringApplication.run(SclamperApplication.class, args);
	}

}
