package com.mental;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.mental.mapper")
@EnableTransactionManagement
@EnableScheduling
@EnableRabbit
public class   MentalCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(MentalCommunityApplication.class, args);
    }
}
