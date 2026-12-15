package com.filespace.shared.exception;

import org.springframework.http.HttpStatus;

public class InvalidFileException extends ApiException {

    public InvalidFileException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, message);
    }
}
