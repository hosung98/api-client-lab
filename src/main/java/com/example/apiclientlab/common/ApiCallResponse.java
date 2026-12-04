package com.example.apiclientlab.common;

/**
 * 외부 API 응답 결과를 공통 형태로 감싼 응답 객체.
 *
 * @param clientType 실제로 호출을 수행한 클라이언트 종류
 * @param statusCode HTTP 응답 상태 코드 (예: 200, 201)
 * @param rawBody    외부 서버가 반환한 원본 응답 문자열(JSON 등)
 * @param elapsedMs  요청 시작부터 응답 수신까지 걸린 소요 시간(밀리초)
 */
public record ApiCallResponse(
        ClientType clientType,
        int statusCode,
        String rawBody,
        long elapsedMs
) {}