package com.ravi.ai_reassignment_engine;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiReassignmentEngineApplication {

	// @SpringBootTest doesn't call main(), so this must be a static block
	// to fire at class-load time and cover both runtime and test contexts.
	// Java uses "Asia/Calcutta" for IST; PostgreSQL only recognises "Asia/Kolkata".
	static {
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
	}

	public static void main(String[] args) {
		SpringApplication.run(AiReassignmentEngineApplication.class, args);
	}

}
