package com.example.literalura.v2;

import com.example.literalura.v2.principal.Principal;
import com.example.literalura.v2.service.LiteraluraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application implements CommandLineRunner {

	@Autowired
	private LiteraluraService literaluraService;

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		Principal principal = new Principal(literaluraService);
		principal.muestraElMenu();
	}
}