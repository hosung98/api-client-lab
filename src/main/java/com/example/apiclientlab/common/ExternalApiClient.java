package com.example.apiclientlab.common;

/**
 * 모든 외부 API 클라이언트 어댑터가 구현해야 하는 공통 전략(Strategy) 인터페이스.
 */
public interface ExternalApiClient {

    /**
     * 이 구현체가 담당하는 ClientType을 반환합니다.
     */
    ClientType supportType();

    /**
     * 공통 요청 객체를 받아 실제 외부 HTTP 호출을 수행하고 공통 응답 객체를 반환합니다.
     */
    ApiCallResponse execute(ApiCallRequest request);
}