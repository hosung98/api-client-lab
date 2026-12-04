package com.example.apiclientlab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * 표준 HttpClient, RestClient, WebClient, ObjectMapper를 스프링 빈으로 등록하는 설정 클래스.
 * 외부 연동 시 무한 대기를 막기 위해 연결(connect) 및 읽기(read) 타임아웃을 명시합니다.
 */
@Configuration
public class HttpClientConfig {

    @Bean
    public HttpClient jdkHttpClient() {
        // TCP 연결 타임아웃 5초를 적용한 JDK 내장 HttpClient 생성
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Bean
    public RestClient.Builder restClientBuilder() {
        // RestClient 내부 요청 팩토리에 연결 5초, 읽기 10초 타임아웃 설정
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder().requestFactory(factory);
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        // 필요 시 기본 헤더, 필터, 코덱 버퍼 크기 등을 빌더에서 공통 구성 가능
        return WebClient.builder();
    }

    @Bean
    public ObjectMapper objectMapper() {
        // Java 객체 -> JSON 문자열 변환에 사용할 ObjectMapper 빈
        return new ObjectMapper();
    }
}