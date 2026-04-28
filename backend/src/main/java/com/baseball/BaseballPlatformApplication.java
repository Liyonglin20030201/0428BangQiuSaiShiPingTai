package com.baseball;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.baseball.mapper")
public class BaseballPlatformApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BaseballPlatformApplication.class, args);
    }
}
