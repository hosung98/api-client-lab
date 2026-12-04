package com.example.apiclientlab.controller;

import com.example.apiclientlab.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 쿼리 파라미터(?type=...)만 바꿔 가며 4가지 외부 API 호출 방식을
 * 같은 GET / POST 엔드포인트로 비교 테스트할 수 있는 컨트롤러.
 */
@RestController
@RequestMapping("/api/lab")
@RequiredArgsConstructor
public class ApiLabController {

    private final ExternalApiClientFactory clientFactory;

    @Value("${external.api.base-url:https://jsonplaceholder.typicode.com}")
    private String baseUrl;

    /**
     * GET 호출 비교 엔드포인트
     * 예시: GET http://localhost:8080/api/lab/get?type=REST_CLIENT&postId=1
     */
    @GetMapping("/get")
    public ApiCallResponse testGet(
            @RequestParam ClientType type,
            @RequestParam(defaultValue = "1") Long postId
    ) {
        ApiCallRequest request = ApiCallRequest.get(
                baseUrl,
                "/posts/" + postId,
                Map.of()
        );
        return clientFactory.getClient(type).execute(request);
    }

    /**
     * POST 호출 비교 엔드포인트
     * 예시: POST http://localhost:8080/api/lab/post?type=OPEN_FEIGN
     */
    @PostMapping("/post")
    public ApiCallResponse testPost(
            @RequestParam ClientType type,
            @RequestBody Map<String, Object> payload
    ) {
        ApiCallRequest request = ApiCallRequest.post(
                baseUrl,
                "/posts",
                payload,
                Map.of("X-Trace-Id", "lab-post-001")
        );
        return clientFactory.getClient(type).execute(request);
    }
}