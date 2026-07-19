package com.lwp.talksystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TalkSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(TalkSystemApplication.class, args);
    }
}
