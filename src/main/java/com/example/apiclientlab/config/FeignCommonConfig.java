package com.example.apiclientlab.config;

import feign.Logger;
import feign.Request;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

/**
 * OpenFeign 클라이언트에 공통 적용할 인터셉터, 타임아웃, 로그 레벨, 에러 디코더 설정.
 * 주의: @Configuration을 붙이면 모든 FeignClient에 전역 적용될 수 있으므로,
 * 특정 클라이언트에만 지정하려면 @FeignClient(configuration = ...)으로 연결하는 패턴이 안전합니다.
 */
public class FeignCommonConfig {

    @Bean
    public RequestInterceptor commonHeadersInterceptor() {
        // 모든 Feign 요청이 나가기 직전에 공통 헤더를 자동 추가합니다.
        return template -> {
            template.header("Accept", "application/json");
            template.header("X-Client-Source", "api-client-lab");
        };
    }

    @Bean
    public Request.Options feignRequestOptions() {
        // 연결 타임아웃 5초, 읽기 타임아웃 10초, 리다이렉트 허용(true)
        return new Request.Options(5, TimeUnit.SECONDS, 10, TimeUnit.SECONDS, true);
    }

    @Bean
    public Logger.Level feignLoggerLevel() {
        // 요청 메서드, URL, 응답 상태 코드, 소요 시간을 남기는 BASIC 레벨
        return Logger.Level.BASIC;
    }

    @Bean
    public ErrorDecoder customErrorDecoder() {
        // HTTP 2xx가 아닌 응답이 왔을 때 예외로 변환하는 디코더
        return (methodKey, response) -> new IllegalStateException(
                "OpenFeign 호출 실패 [%s] HTTP %d".formatted(methodKey, response.status())
        );
    }
}