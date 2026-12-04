# api-client-lab

외부 REST API 호출 방식 4가지(`HttpClient`, `RestClient`, `WebClient`, `OpenFeign`)를 **공통 인터페이스(`ExternalApiClient`)와 팩토리(`ExternalApiClientFactory`)**로 추상화해 비교·실습하기 위한 Spring Boot 프로젝트입니다.

> **참고:** `RestTemplate`은 Spring Framework 7.1부터 `@Deprecated(since = "7.1", forRemoval = true)`가 적용되어 8.0에서 제거될 예정이므로, 본 실습에서는 신규 표준인 `RestClient`와 선언형 `OpenFeign`을 중심으로 구성했습니다.

---

## 1. 지원하는 호출 방식 (`ClientType`)

| 구분 | `ClientType` | 기반 기술 | 특징 및 용도 |
| :--- | :--- | :--- | :--- |
| **1** | `HTTP_CLIENT` | `java.net.http.HttpClient` (JDK 11+) | 외부 HTTP 클라이언트 라이브러리 없이 표준 API로 저수준 요청/타임아웃 제어 |
| **2** | `REST_CLIENT` | Spring `RestClient` (Spring 6.1+) | 최신 Spring Boot 동기 호출 기본 권장 클라이언트, 유창한 체이닝 API |
| **3** | `WEB_CLIENT` | Spring WebFlux `WebClient` | 논블로킹/리액티브 기반 클라이언트 (본 공통 인터페이스에서는 `.block()`으로 동기 응답 수집) |
| **4** | `OPEN_FEIGN` | Spring Cloud OpenFeign (구 Netflix) | 인터페이스와 어노테이션(`@FeignClient`, `@GetMapping`, `@PostMapping`) 기반 선언형 호출 |

---

## 2. 프로젝트 구조

```text
api-client-lab/
├── build.gradle
├── src/
│   ├── main/
│   │   ├── java/com/example/apiclientlab/
│   │   │   ├── ApiClientLabApplication.java
│   │   │   ├── common/
│   │   │   │   ├── ClientType.java
│   │   │   │   ├── ApiCallRequest.java
│   │   │   │   ├── ApiCallResponse.java
│   │   │   │   ├── ExternalApiClient.java
│   │   │   │   └── ExternalApiClientFactory.java
│   │   │   ├── config/
│   │   │   │   ├── HttpClientConfig.java
│   │   │   │   └── FeignCommonConfig.java
│   │   │   ├── feign/
│   │   │   │   └── JsonPlaceholderFeignClient.java
│   │   │   ├── client/
│   │   │   │   ├── StandardHttpClientAdapter.java
│   │   │   │   ├── RestClientAdapterImpl.java
│   │   │   │   ├── WebClientAdapterImpl.java
│   │   │   │   └── OpenFeignClientAdapter.java
│   │   │   └── controller/
│   │   │       └── ApiLabController.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/example/apiclientlab/
│           └── ApiClientLabApplicationTests.java
