package com.example.split_bill;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SplitBillApplication {

    private static final Logger log = LoggerFactory.getLogger(SplitBillApplication.class);

    public static void main(String[] args) {
		SpringApplication.run(SplitBillApplication.class, args);

        log.info("Application started");
	}


}
