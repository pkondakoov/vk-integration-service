package org.example.vk.controller.exception;

import lombok.Getter;

@Getter
public class VkApiException extends RuntimeException {

    private final Integer errorCode;

    public VkApiException(Integer errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
