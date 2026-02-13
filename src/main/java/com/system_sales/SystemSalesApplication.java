package com.system_sales;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class SystemSalesApplication {

	public static void main(String[] args) {
		SpringApplication.run(SystemSalesApplication.class, args);
	}

}
