package com.example.apiclientlab.feign;

import com.example.apiclientlab.config.FeignCommonConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 선언형 HTTP 클라이언트(OpenFeign) 인터페이스.
 * 구현 클래스를 직접 작성하지 않아도 Spring Cloud가 동적 프록시를 만들어 호출을 처리합니다.
 */
@FeignClient(
        name = "jsonPlaceholderFeignClient",
        url = "${external.api.base-url:https://jsonplaceholder.typicode.com}",
        configuration = FeignCommonConfig.class
)
public interface JsonPlaceholderFeignClient {

    // GET /posts/{id} 경로 변수 치환 호출
    @GetMapping("/posts/{id}")
    String getPostById(@PathVariable("id") Long id);

    // GET /posts?key=value 쿼리 파라미터 맵 바인딩 호출
    @GetMapping("/posts")
    String getPosts(@RequestParam Map<String, String> queryParams);

    // POST /posts 동적 헤더 + JSON 요청 바디 전송
    @PostMapping("/posts")
    String createPost(
            @RequestHeader Map<String, String> headers,
            @RequestBody Object body
    );
}