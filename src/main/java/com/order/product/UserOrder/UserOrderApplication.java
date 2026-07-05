package com.order.product.UserOrder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class UserOrderApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserOrderApplication.class, args);
	}

}
