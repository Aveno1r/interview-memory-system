package com.sx.interviewmemory;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

@MapperScan("com.sx.interviewmemory.mapper")
@SpringBootApplication
public class InterviewMemoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(InterviewMemoryApplication.class, args);
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
