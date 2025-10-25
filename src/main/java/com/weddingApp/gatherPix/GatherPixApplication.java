package com.weddingApp.gatherPix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GatherPixApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatherPixApplication.class, args);
	}

}
