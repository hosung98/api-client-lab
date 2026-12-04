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
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
/**
 * 2번 방식: Spring Framework 6.1+ / Spring Boot 3.2+의 현대적 동기식 RestClient 어댑터.
 * RestTemplate을 대체하는 공식 동기 클라이언트이며 가독성 높은 체이닝 API를 제공합니다.
 */
@Component
@RequiredArgsConstructor
public class RestClientAdapterImpl implements ExternalApiClient {

    private final RestClient.Builder restClientBuilder;

    @Override
    public ClientType supportType() {
        return ClientType.REST_CLIENT;
    }

    @Override
    public ApiCallResponse execute(ApiCallRequest request) {
        long start = System.currentTimeMillis();

        // 대상 URI 및 쿼리 파라미터 조립
        UriComponentsBuilder uriBuilder = UriComponentsBuilder
                .fromUriString(request.baseUrl() + request.path());
        if (request.queryParams() != null) {
            request.queryParams().forEach(uriBuilder::queryParam);
        }
        URI uri = uriBuilder.build().toUri();

        RestClient restClient = restClientBuilder.build();

        // GET / POST 분기 처리
        RestClient.RequestBodySpec spec;
        if (request.method() == HttpMethod.GET) {
            spec = (RestClient.RequestBodySpec) restClient.get().uri(uri);
        } else if (request.method() == HttpMethod.POST) {
            RestClient.RequestBodyUriSpec postSpec = restClient.post();
            spec = postSpec.uri(uri).contentType(MediaType.APPLICATION_JSON);
            if (request.body() != null) {
                spec = spec.body(request.body());
            }
        } else {
            throw new UnsupportedOperationException("지원하지 않는 메서드: " + request.method());
        }

        // 요청 헤더 적용
        if (request.headers() != null) {
            request.headers().forEach(spec::header);
        }

        // retrieve()로 응답을 받고 toEntity(String.class)로 상태 코드와 바디를 함께 가져옵니다.
        ResponseEntity<String> response = spec
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toEntity(String.class);

        return new ApiCallResponse(
                supportType(),
                response.getStatusCode().value(),
                response.getBody(),
                System.currentTimeMillis() - start
        );
    }
}