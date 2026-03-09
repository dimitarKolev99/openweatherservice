package com.weatherapi.openweatherservice;

import org.springframework.boot.SpringApplication;

public class TestOpenweatherserviceApplication {

	public static void main(String[] args) {
		SpringApplication.from(OpenweatherserviceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
