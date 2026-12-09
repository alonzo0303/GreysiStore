package com.greysistore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GreysiStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(GreysiStoreApplication.class, args);
	}

}
