package com.example.apiclientlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Spring Boot 진입점.
 * @EnableFeignClients를 선언해야 @FeignClient 인터페이스를 스캔해 프록시 빈을 생성합니다.
 */
@EnableFeignClients
@SpringBootApplication
public class ApiClientLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiClientLabApplication.class, args);
    }

}
