package com.example.apiclientlab.client;

import com.example.apiclientlab.common.ApiCallRequest;
import com.example.apiclientlab.common.ApiCallResponse;
import com.example.apiclientlab.common.ClientType;
import com.example.apiclientlab.common.ExternalApiClient;
import com.example.apiclientlab.feign.JsonPlaceholderFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 4번 방식: 선언형 Feign 인터페이스(JsonPlaceholderFeignClient)를
 * 공통 규격(ExternalApiClient)에 연결하는 어댑터 클래스.
 */
@Component
@RequiredArgsConstructor
public class OpenFeignClientAdapter implements ExternalApiClient {

    private final JsonPlaceholderFeignClient feignClient;

    @Override
    public ClientType supportType() {
        return ClientType.OPEN_FEIGN;
    }

    @Override
    public ApiCallResponse execute(ApiCallRequest request) {
        long start = System.currentTimeMillis();
        String resultBody;

        if (request.method() == HttpMethod.GET) {
            // /posts/{숫자} 형태면 단건 조회 메서드, 그 외에는 쿼리 파라미터 기반 목록 조회 호출
            if (request.path() != null && request.path().matches("/posts/\\d+")) {
                Long id = Long.parseLong(request.path().substring("/posts/".length()));
                resultBody = feignClient.getPostById(id);
            } else {
                resultBody = feignClient.getPosts(
                        request.queryParams() != null ? request.queryParams() : Collections.emptyMap()
                );
            }
        } else if (request.method() == HttpMethod.POST) {
            resultBody = feignClient.createPost(
                    request.headers() != null ? request.headers() : Collections.emptyMap(),
                    request.body() != null ? request.body() : Collections.emptyMap()
            );
        } else {
            throw new UnsupportedOperationException("지원하지 않는 메서드: " + request.method());
        }

        return new ApiCallResponse(
                supportType(),
                200,
                resultBody,
                System.currentTimeMillis() - start
        );
    }
}