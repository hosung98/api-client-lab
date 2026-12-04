package com.example.apiclientlab.client;

import com.example.apiclientlab.common.ApiCallRequest;
import com.example.apiclientlab.common.ApiCallResponse;
import com.example.apiclientlab.common.ClientType;
import com.example.apiclientlab.common.ExternalApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * 1번 방식: JDK 11+ 표준 java.net.http.HttpClient를 감싼 어댑터.
 * 외부 HTTP 클라이언트 의존성 없이 표준 라이브러리만으로 GET/POST 요청을 보냅니다.
 */
@Component
@RequiredArgsConstructor
public class StandardHttpClientAdapter implements ExternalApiClient {

    private final HttpClient jdkHttpClient;
    private final ObjectMapper objectMapper;

    @Override
    public ClientType supportType() {
        return ClientType.HTTP_CLIENT;
    }

    @Override
    public ApiCallResponse execute(ApiCallRequest request) {
        long start = System.currentTimeMillis();
        try {
            // baseUrl + path 조합 후 queryParams를 쿼리 스트링으로 붙입니다.
            UriComponentsBuilder uriBuilder = UriComponentsBuilder
                    .fromUriString(request.baseUrl() + request.path());
            if (request.queryParams() != null) {
                request.queryParams().forEach(uriBuilder::queryParam);
            }
            URI uri = URI.create(uriBuilder.toUriString());

            // 요청별 타임아웃(10초)과 기본 Accept 헤더 설정
            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json");

            // 전달받은 커스텀 헤더 추가
            if (request.headers() != null) {
                for (Map.Entry<String, String> entry : request.headers().entrySet()) {
                    reqBuilder.header(entry.getKey(), entry.getValue());
                }
            }

            // HTTP 메서드에 따라 GET 또는 JSON 문자열 바디를 담은 POST 요청 구성
            if (request.method() == HttpMethod.GET) {
                reqBuilder.GET();
            } else if (request.method() == HttpMethod.POST) {
                String json = request.body() != null
                        ? objectMapper.writeValueAsString(request.body())
                        : "{}";
                reqBuilder.header("Content-Type", "application/json");
                reqBuilder.POST(HttpRequest.BodyPublishers.ofString(json));
            } else {
                throw new UnsupportedOperationException("지원하지 않는 메서드: " + request.method());
            }

            // 동기 방식으로 요청 전송 후 응답 바디를 문자열로 수신
            HttpResponse<String> response = jdkHttpClient.send(
                    reqBuilder.build(),
                    HttpResponse.BodyHandlers.ofString()
            );

            return new ApiCallResponse(
                    supportType(),
                    response.statusCode(),
                    response.body(),
                    System.currentTimeMillis() - start
            );
        } catch (Exception e) {
            throw new IllegalStateException("HttpClient 호출 중 오류 발생", e);
        }
    }
}