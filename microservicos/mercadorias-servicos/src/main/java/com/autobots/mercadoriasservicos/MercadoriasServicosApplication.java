package com.autobots.mercadoriasservicos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MercadoriasServicosApplication {

	public static void main(String[] args) {
		SpringApplication.run(MercadoriasServicosApplication.class, args);
	}

}
