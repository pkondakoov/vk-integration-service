package org.example.vk.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.vk.controller.exception.InvalidEntityStateException;
import org.example.vk.controller.request.UserGroupRequest;
import org.example.vk.controller.response.UserGroupResponse;
import org.example.vk.service.VkService;
import org.example.vk.service.http_client.VkHttpClient;
import org.example.vk.service.http_client.response.VkMemberResponse;
import org.example.vk.service.http_client.response.VkUserResponse;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VkServiceImpl implements VkService {

    private final VkHttpClient vkHttpClient;

    @Override
    public UserGroupResponse getUserInfo(String token, UserGroupRequest request) {
        VkUserResponse userResponse = vkHttpClient.getUser(token, request.getUserId().toString());
        VkMemberResponse member = vkHttpClient.getMember(token, request.getUserId().toString(), request.getGroupId().toString());
        VkUserResponse.VkUser user = Optional.ofNullable(userResponse.getResponse())
                .flatMap(list -> list.stream().findFirst())
                .orElseThrow(() -> new InvalidEntityStateException(String.format("Пользователь с ID=%s не найден в VK", request.getUserId())));
        return UserGroupResponse.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .middleName(null) // VK API не отдает отчество
                .member(member != null && member.getIsMember() == 1)
                .build();
    }
}
