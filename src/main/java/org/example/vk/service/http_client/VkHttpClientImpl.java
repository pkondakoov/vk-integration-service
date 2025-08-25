package org.example.vk.service.http_client;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.ProducerTemplate;
import org.example.vk.controller.exception.VkApiException;
import org.example.vk.service.http_client.response.VkMemberResponse;
import org.example.vk.service.http_client.response.VkUserResponse;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class VkHttpClientImpl implements VkHttpClient {

    private final ProducerTemplate template;
    private final ObjectMapper objectMapper;
    private final VkProperties properties;

    @Override
    public VkUserResponse getUser(String token, String userId) {
        log.info("VK getUser called: userId={}", userId);
        String query = toQuery(Map.of(
                "user_ids", userId,
                "v", properties.getApiVersion()
        ));
        return callVk("direct:vkUsersGet", query, token, VkUserResponse.class);
    }

    @Override
    public VkMemberResponse getMember(String token, String userId, String groupId) {
        log.info("VK getMember called: userId={}, groupId={}", userId, groupId);
        String query = toQuery(Map.of(
                "user_id", userId,
                "group_id", groupId,
                "v", properties.getApiVersion()
        ));
        return callVk("direct:vkGroupsIsMember", query, token, VkMemberResponse.class);
    }

    private <T> T callVk(String endpoint, String query, String token, Class<T> clazz) {
        Map<String, Object> headers = Map.of("CamelHttpQuery", query, "Authorization", "Bearer " + token);
        String body = template.requestBodyAndHeaders(endpoint, null, headers, String.class);
        log.info("VK response parsed successfully");
        return parse(body, clazz);
    }

    private String toQuery(Map<String, String> params) {
        return params.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private <T> T parse(String body, Class<T> clazz) {
        try {
            // Проверяем, есть ли ошибка VK
            if (body.contains("\"error\"")) {
                Map<String, Object> errorMap = objectMapper.readValue(body, Map.class);
                Map<String, Object> error = (Map<String, Object>) errorMap.get("error");
                Integer errorCode = (Integer) error.get("error_code");
                String errorMsg = (String) error.get("error_msg");
                throw new VkApiException(errorCode, errorMsg);
            }
            return objectMapper.readValue(body, clazz);
        } catch (VkApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to parse VK response: {}", body, e);
            throw new RuntimeException("VK parse error", e);
        }
    }
}

