package com.example.renderspringai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@Service
public class GroqMenuService {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GroqMenuService(
            @Value("${groq.api-key:}") String apiKey,
            @Value("${groq.model:openai/gpt-oss-120b}") String model
    ) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .build();
    }

    public String recommend(Map<String, String> preferences) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "서버에 GROQ_API_KEY 환경변수가 설정되지 않았습니다."
            );
        }

        String style = valueOf(preferences, "style", "상관없음");
        String mood = valueOf(preferences, "mood", "든든하고 맛있는 메뉴");
        String budget = valueOf(preferences, "budget", "1인 1만 원 내외");
        String avoid = valueOf(preferences, "avoid", "없음");
        String memo = valueOf(preferences, "memo", "없음");

        String userPrompt = """
                오늘 점심 메뉴를 추천해 주세요.
                
                [사용자 조건]
                - 선호 음식: %s
                - 오늘의 기분/상황: %s
                - 예산: %s
                - 제외할 음식: %s
                - 추가 요청: %s
                
                [응답 형식]
                1. 가장 추천하는 메뉴를 하나 선정하고 메뉴명을 눈에 띄게 표시해 주세요.
                2. 왜 이 메뉴가 조건에 맞는지 2~3문장으로 설명해 주세요.
                3. 대안 메뉴를 2개 추천하고 각각 짧은 이유를 붙여 주세요.
                4. 마지막에 오늘의 한마디를 짧게 덧붙여 주세요.
                5. 한국어로 친근하고 간결하게 답변해 주세요.
                6. 실제 식당의 영업 여부나 가격을 확인한 것처럼 말하지 말고, 가격은 예산에 맞춘 대략적인 제안으로만 다뤄 주세요.
                """.formatted(style, mood, budget, avoid, memo);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "당신은 사용자의 취향과 상황을 고려해 현실적인 한국 점심 메뉴를 추천하는 메뉴 큐레이터입니다."),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.8,
                "max_completion_tokens", 700
        );

        try {
            Map response = restClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            if (response == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Groq API에서 빈 응답을 받았습니다.");
            }

            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "추천 결과를 찾을 수 없습니다.");
            }

            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            Object content = message == null ? null : message.get("content");

            if (!(content instanceof String result) || result.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI가 추천 내용을 반환하지 않았습니다.");
            }

            return result.trim();
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Groq API 요청에 실패했습니다. HTTP " + e.getStatusCode().value()
            );
        }
    }

    private String valueOf(Map<String, String> values, String key, String fallback) {
        String value = values == null ? null : values.get(key);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim().substring(0, Math.min(value.trim().length(), 300));
    }
}
