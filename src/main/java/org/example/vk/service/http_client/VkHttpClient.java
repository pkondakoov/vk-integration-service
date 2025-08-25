package org.example.vk.service.http_client;

import org.example.vk.service.http_client.response.VkMemberResponse;
import org.example.vk.service.http_client.response.VkUserResponse;

public interface VkHttpClient {
    VkUserResponse getUser(String token, String userId);

    VkMemberResponse getMember(String token, String userId, String groupId);
}
