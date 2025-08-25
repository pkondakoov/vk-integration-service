package org.example.vk.service.http_client;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.ProducerTemplate;
import org.example.vk.controller.exception.VkApiException;
import org.example.vk.service.http_client.response.VkBaseResponse;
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

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String CAMEL_HTTP_QUERY_HEADER = "CamelHttpQuery";
    private static final String AUTHORIZATION_HEADER = "Authorization";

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

    private <T extends VkBaseResponse> T callVk(String endpoint, String query, String token, Class<T> clazz) {
        Map<String, Object> headers = Map.of(CAMEL_HTTP_QUERY_HEADER, query, AUTHORIZATION_HEADER, BEARER_PREFIX + token);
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

    private <T extends VkBaseResponse> T parse(String body, Class<T> clazz) {
        try {
            T response = objectMapper.readValue(body, clazz);
            if (response.hasError()) {
                throw new VkApiException(response.getError().getErrorCode(), response.getError().getErrorMsg());
            }
            return response;
        } catch (VkApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to parse VK response: {}", body, e);
            throw new RuntimeException("VK parse error", e);
        }
    }
}

