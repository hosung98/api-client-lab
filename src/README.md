api-client-lab/
├── build.gradle                                  # Gradle 빌드 스크립트 (Boot, Web, WebFlux, OpenFeign 의존성)
├── src/
│   ├── main/
│   │   ├── java/com/example/apiclientlab/
│   │   │   ├── ApiClientLabApplication.java      # 메인 실행 클래스 (@SpringBootApplication + @EnableFeignClients)

│   │   │   ├── common/                         # 공통 규격 계층 (기술 독립적)
│   │   │   │   ├── ClientType.java               # 지원 클라이언트 식별자 (HTTP_CLIENT, REST_CLIENT, WEB_CLIENT, OPEN_FEIGN)
│   │   │   │   ├── ApiCallRequest.java           # 공통 요청 모델 (method, baseUrl, path, headers, queryParams, body)
│   │   │   │   ├── ApiCallResponse.java          # 공통 응답 모델 (clientType, statusCode, rawBody, elapsedMs)
│   │   │   │   ├── ExternalApiClient.java        # 공통 전략 인터페이스 (supportType(), execute())
│   │   │   │   └── ExternalApiClientFactory.java # ClientType -> ExternalApiClient 구현체 매핑 팩토리

│   │   │   ├── config/                         # 설정 계층 (빈 생성 및 공통 정책)
│   │   │   │   ├── HttpClientConfig.java         # HttpClient, RestClient.Builder, WebClient.Builder, ObjectMapper 빈 등록
│   │   │   │   └── FeignCommonConfig.java        # Feign 공통 헤더 인터셉터, 타임아웃, 로그 레벨, ErrorDecoder 설정

│   │   │   ├── feign/                          # 선언형 클라이언트 정의 계층
│   │   │   │   └── JsonPlaceholderFeignClient.java # @FeignClient 기반 GET/POST 인터페이스 선언

│   │   │   ├── client/                         # 전송 기술 어댑터 계층 (4가지 구현체)
│   │   │   │   ├── StandardHttpClientAdapter.java# JDK 11+ java.net.http.HttpClient 구현체
│   │   │   │   ├── RestClientAdapterImpl.java    # Spring 6.1+ RestClient 동기 구현체
│   │   │   │   ├── WebClientAdapterImpl.java     # WebFlux WebClient 구현체 (동기 래퍼용 .block() 적용)
│   │   │   │   └── OpenFeignClientAdapter.java   # JsonPlaceholderFeignClient를 ExternalApiClient로 감싼 어댑터

│   │   │   └── controller/                     # 외부 진입점 (실습 호출용 API)
│   │   │       └── ApiLabController.java         # /api/lab/get, /api/lab/post 비교 테스트 컨트롤러
│   │   └── resources/
│   │       └── application.yml                   # 서버 포트, 외부 API base-url, Feign 로그 레벨 설정
│   └── test/
│       └── java/com/example/apiclientlab/
│           └── ApiClientLabApplicationTests.java # 스프링 컨텍스트 로딩 및 4개 어댑터 빈 등록 검증 테스트