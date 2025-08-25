package org.example.vk.service;

import org.example.vk.controller.request.UserGroupRequest;
import org.example.vk.controller.response.UserGroupResponse;

public interface VkService {

    UserGroupResponse getUserInfo(String token, UserGroupRequest request);
}
