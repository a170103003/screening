package com.mitac.screening;

import com.mitac.PreCheck.config.LegacyWsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.mitac.screening", "com.mitac.PreCheck"})
@EnableConfigurationProperties(LegacyWsProperties.class)
public class ScreeningApplication {

	public static void main(String[] args) {
		SpringApplication.run(ScreeningApplication.class, args);
	}

}
