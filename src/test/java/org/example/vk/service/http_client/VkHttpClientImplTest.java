package org.example.vk.service.http_client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.ProducerTemplate;
import org.example.vk.controller.exception.VkApiException;
import org.example.vk.service.http_client.response.VkBaseResponse;
import org.example.vk.service.http_client.response.VkUserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VkHttpClientImplTest {
    @Mock
    private ProducerTemplate template;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private VkProperties properties;
    @InjectMocks
    private VkHttpClientImpl vkHttpClient;

    @Test
    void getUserSuccess() throws Exception {
        String userId = "123";
        String token = "token";
        String responseJson = """
                {"response":[{"id":123,"first_name":"Ivan","last_name":"Ivanov"}]}
                """;

        when(properties.getApiVersion()).thenReturn("5.131");
        when(template.requestBodyAndHeaders(anyString(), isNull(), anyMap(), eq(String.class)))
                .thenReturn(responseJson);
        VkUserResponse vkUserResponse = new VkUserResponse(
                List.of(new VkUserResponse.VkUser(123, "Ivan", "Ivanov"))
        );
        when(objectMapper.readValue(responseJson, VkUserResponse.class)).thenReturn(vkUserResponse);


        VkUserResponse response = vkHttpClient.getUser(token, userId);

        assertNotNull(response);
        assertEquals(123, response.getResponse().get(0).getId());
        assertEquals("Ivan", response.getResponse().get(0).getFirstName());
    }

    @Test
    void getUserVkError() throws Exception {
        String userId = "123";
        String token = "token";
        String responseJson = """
                {"error":{"error_code":5,"error_msg":"User authorization failed"}}
                """;

        when(properties.getApiVersion()).thenReturn("5.131");
        when(template.requestBodyAndHeaders(anyString(), isNull(), anyMap(), eq(String.class)))
                .thenReturn(responseJson);

        VkUserResponse errorResponse = new VkUserResponse();
        VkBaseResponse.Error error = new VkBaseResponse.Error();
        error.setErrorCode(5);
        error.setErrorMsg("User authorization failed");
        errorResponse.setError(error);

        when(objectMapper.readValue(responseJson, VkUserResponse.class)).thenReturn(errorResponse);

        VkApiException ex = assertThrows(VkApiException.class, () ->
                vkHttpClient.getUser(token, userId)
        );
        assertEquals(5, ex.getErrorCode());
        assertEquals("User authorization failed", ex.getMessage());
    }

}