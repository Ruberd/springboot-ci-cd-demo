// src/main/java/com/example/demo/SpringbootCiCdDemoApplication.java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@SpringBootApplication
@RestController
public class SpringbootCiCdDemoApplication {

	@GetMapping("/")
	public String home() {
		return "Spring Boot CI/CD Demo Application - Version 1.0";
	}

	@GetMapping("/api/hello")
	public String hello() {
		return "Hello from CI/CD Pipeline!";
	}

	@GetMapping("/api/info")
	public String info() {
		return "Application Information: Built with Jenkins + Docker + GitHub";
	}

	public static void main(String[] args) {
		SpringApplication.run(SpringbootCiCdDemoApplication.class, args);
	}
}