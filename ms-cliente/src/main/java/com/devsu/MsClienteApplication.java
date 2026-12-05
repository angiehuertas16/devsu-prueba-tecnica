package com.devsu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import com.devsu.common.exception.GlobalExceptionHandler;


@SpringBootApplication
@Import(GlobalExceptionHandler.class)
public class MsClienteApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsClienteApplication.class, args);
	
	}

}
