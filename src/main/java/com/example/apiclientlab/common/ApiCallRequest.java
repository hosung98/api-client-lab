package com.example.apiclientlab.common;

import org.springframework.http.HttpMethod;

import java.util.Collections;
import java.util.Map;

/**
 * 외부 API 요청을 표준화한 불변 요청 객체(Java record).
 *
 * @param method      HTTP 메서드 (GET, POST 등)
 * @param baseUrl     대상 서버 기본 URL (예: https://jsonplaceholder.typicode.com)
 * @param path        리소스 경로 (예: /posts/1, /posts)
 * @param headers     추가 요청 헤더 맵 (인증 토큰, Trace ID 등)
 * @param queryParams 쿼리 스트링 파라미터 맵 (?key=value)
 * @param body        POST 등에서 전송할 요청 바디 객체 (JSON으로 직렬화됨)
 */
public record ApiCallRequest(
        HttpMethod method,
        String baseUrl,
        String path,
        Map<String, String> headers,
        Map<String, String> queryParams,
        Object body
) {
    /**
     * GET 요청을 간편하게 생성하는 정적 팩토리 메서드.
     */
    public static ApiCallRequest get(String baseUrl, String path, Map<String, String> queryParams) {
        return new ApiCallRequest(
                HttpMethod.GET,
                baseUrl,
                path,
                Collections.emptyMap(),
                queryParams != null ? queryParams : Collections.emptyMap(),
                null
        );
    }

    /**
     * POST 요청을 간편하게 생성하는 정적 팩토리 메서드.
     */
    public static ApiCallRequest post(String baseUrl, String path, Object body, Map<String, String> headers) {
        return new ApiCallRequest(
                HttpMethod.POST,
                baseUrl,
                path,
                headers != null ? headers : Collections.emptyMap(),
                Collections.emptyMap(),
                body
        );
    }
}