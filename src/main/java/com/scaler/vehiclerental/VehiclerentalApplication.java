package com.scaler.vehiclerental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class VehiclerentalApplication {

	public static void main(String[] args) {
		SpringApplication.run(VehiclerentalApplication.class, args);
	}

}
