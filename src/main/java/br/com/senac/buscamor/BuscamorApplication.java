package br.com.senac.buscamor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BuscamorApplication {

	public static void main(String[] args) {
		SpringApplication.run(BuscamorApplication.class, args);
	}

}
