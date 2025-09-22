package com.intellias.mentorship.traffic_service;

import org.springframework.boot.SpringApplication;

public class TestTrafficServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(TrafficServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
