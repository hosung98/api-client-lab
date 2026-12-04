package com.example.apiclientlab.common;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 스프링 컨테이너에 등록된 모든 ExternalApiClient 구현체를 수집해
 * ClientType 기준으로 빠르게 조회할 수 있도록 보관하는 팩토리 클래스.
 */
@Component
public class ExternalApiClientFactory {

    // Enum 키 전용 맵으로 메모리 효율과 조회 성능이 좋습니다.
    private final Map<ClientType, ExternalApiClient> clientMap = new EnumMap<>(ClientType.class);

    // 생성자 주입으로 @Component가 붙은 모든 ExternalApiClient 빈을 자동 주입받습니다.
    public ExternalApiClientFactory(List<ExternalApiClient> clients) {
        for (ExternalApiClient client : clients) {
            clientMap.put(client.supportType(), client);
        }
    }

    /**
     * 요청한 ClientType에 맞는 구현체를 반환합니다.
     */
    public ExternalApiClient getClient(ClientType type) {
        ExternalApiClient client = clientMap.get(type);
        if (client == null) {
            throw new IllegalArgumentException("지원하지 않는 ClientType입니다: " + type);
        }
        return client;
    }
}