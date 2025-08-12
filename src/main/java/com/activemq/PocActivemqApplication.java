package com.activemq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

@SpringBootApplication
@EnableJms
public class PocActivemqApplication {

    public static void main(String[] args) {
        SpringApplication.run(PocActivemqApplication.class, args);
    }

}
