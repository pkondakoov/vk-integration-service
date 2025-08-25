package org.example.vk.service.impl;

import org.example.vk.controller.exception.InvalidEntityStateException;
import org.example.vk.controller.request.UserGroupRequest;
import org.example.vk.controller.response.UserGroupResponse;
import org.example.vk.service.http_client.VkHttpClient;
import org.example.vk.service.http_client.response.VkMemberResponse;
import org.example.vk.service.http_client.response.VkUserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VkServiceImplTest {

    @Mock
    private VkHttpClient vkHttpClient;

    @InjectMocks
    private VkServiceImpl vkService;

    @Test
    void getUserInfoSuccess() {
        UserGroupRequest request = new UserGroupRequest();
        request.setUserId(123L);
        request.setGroupId(456L);

        VkUserResponse vkUser = new VkUserResponse();
        VkUserResponse.VkUser user = new VkUserResponse.VkUser();
        user.setId(123);
        user.setFirstName("Ivan");
        user.setLastName("Ivanov");
        vkUser.setResponse(List.of(user));

        VkMemberResponse memberResponse = new VkMemberResponse();
        memberResponse.setIsMember(1);

        when(vkHttpClient.getUser(anyString(), anyString())).thenReturn(vkUser);
        when(vkHttpClient.getMember(anyString(), anyString(), anyString())).thenReturn(memberResponse);

        UserGroupResponse response = vkService.getUserInfo("token", request);

        assertNotNull(response);
        assertEquals("Ivan", response.getFirstName());
        assertTrue(response.getMember());
    }

    @Test
    void getUserInfoUserNotFound() {
        UserGroupRequest request = new UserGroupRequest();
        request.setUserId(123L);
        request.setGroupId(456L);

        VkUserResponse vkUser = new VkUserResponse();
        vkUser.setResponse(List.of());

        when(vkHttpClient.getUser(anyString(), anyString())).thenReturn(vkUser);

        InvalidEntityStateException ex = assertThrows(InvalidEntityStateException.class,
                () -> vkService.getUserInfo("token", request));

        assertTrue(ex.getMessage().contains("123"));
    }
}
