package org.example.vk.controller.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(VkApiException.class)
    public ResponseEntity<Map<String, Object>> handleVkError(VkApiException ex) {
        return ResponseEntity.status(400).body(Map.of(
                "error", "VK_API_ERROR",
                "code", ex.getErrorCode(),
                "message", ex.getMessage()
        ));
    }
}
