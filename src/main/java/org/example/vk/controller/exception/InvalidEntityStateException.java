package org.example.vk.controller.exception;

import lombok.Getter;

public class InvalidEntityStateException extends RuntimeException {

    @Getter
    private Object response;

    public InvalidEntityStateException(String message) {
        super(message);
    }

    public InvalidEntityStateException(String message, Object response) {
        super(message);
        this.response = response;
    }

    public InvalidEntityStateException(Object response) {
        super("");
        this.response = response;
    }
}
