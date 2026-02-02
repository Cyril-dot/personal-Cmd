package com.cmd.MyCmd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MyCmdApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyCmdApplication.class, args);
	}

}
