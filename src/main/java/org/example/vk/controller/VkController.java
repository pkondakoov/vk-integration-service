package org.example.vk.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.vk.controller.request.UserGroupRequest;
import org.example.vk.controller.response.UserGroupResponse;
import org.example.vk.service.VkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1/vk")
public class VkController {

    private final VkService service;

    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/user_info")
    public ResponseEntity<UserGroupResponse> userInfo(@RequestHeader("vk_service_token") String token, @Valid @RequestBody UserGroupRequest request) {
        log.info("User info create Request: user_id={}", request.getUserId());
        return ResponseEntity.ok(service.getUserInfo(token, request));
    }
}

