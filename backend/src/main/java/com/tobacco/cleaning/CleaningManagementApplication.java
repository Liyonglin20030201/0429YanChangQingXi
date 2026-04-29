package com.tobacco.cleaning;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.tobacco.cleaning.mapper")
public class CleaningManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(CleaningManagementApplication.class, args);
    }
}
