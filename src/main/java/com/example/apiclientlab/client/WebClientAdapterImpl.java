package com.example.apiclientlab.client;

import com.example.apiclientlab.common.ApiCallRequest;
import com.example.apiclientlab.common.ApiCallResponse;
import com.example.apiclientlab.common.ClientType;
import com.example.apiclientlab.common.ExternalApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;

/**
 * Spring WebFlux 기반 WebClient 어댑터.
 */
@Component
@RequiredArgsConstructor
public class WebClientAdapterImpl implements ExternalApiClient {

    private final WebClient.Builder webClientBuilder;

    @Override
    public ClientType supportType() {
        return ClientType.WEB_CLIENT;
    }

    @Override
    public ApiCallResponse execute(ApiCallRequest request) {
        long start = System.currentTimeMillis();

        // baseUrl + path 조합 후 queryParams 추가
        UriComponentsBuilder uriBuilder = UriComponentsBuilder
                .fromUriString(request.baseUrl() + request.path());
        if (request.queryParams() != null) {
            request.queryParams().forEach(uriBuilder::queryParam);
        }
        URI uri = uriBuilder.build().toUri();

        WebClient webClient = webClientBuilder.build();

        // GET과 POST 모두 최종 실행 단계는 RequestHeadersSpec<?>로 통일
        WebClient.RequestHeadersSpec<?> headersSpec;
        if (request.method() == HttpMethod.GET) {
            headersSpec = webClient.get().uri(uri);
        } else if (request.method() == HttpMethod.POST) {
            // contentType() 반환 타입이 RequestBodySpec이므로 여기서 bodyValue() 호출 가능
            WebClient.RequestBodySpec bodySpec = webClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON);

            if (request.body() != null) {
                headersSpec = bodySpec.bodyValue(request.body());
            } else {
                headersSpec = bodySpec;
            }
        } else {
            throw new UnsupportedOperationException("지원하지 않는 메서드: " + request.method());
        }

        // 커스텀 헤더가 있으면 RequestHeadersSpec에 추가
        if (request.headers() != null) {
            WebClient.RequestHeadersSpec<?> finalSpec = headersSpec;
            headersSpec = finalSpec.headers(httpHeaders ->
                    request.headers().forEach(httpHeaders::set)
            );
        }

        // 응답 수신 후 동기 인터페이스(ExternalApiClient) 규격에 맞춰 최대 10초 대기
        ResponseEntity<String> response = headersSpec
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toEntity(String.class)
                .block(Duration.ofSeconds(10));

        int statusCode = response != null ? response.getStatusCode().value() : 500;
        String body = response != null ? response.getBody() : "";

        return new ApiCallResponse(
                supportType(),
                statusCode,
                body,
                System.currentTimeMillis() - start
        );
    }
}