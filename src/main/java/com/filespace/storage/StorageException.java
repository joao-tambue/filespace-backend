package com.filespace.storage;

import org.springframework.http.HttpStatus;

import com.filespace.shared.exception.ApiException;

public class StorageException extends ApiException {

    public StorageException(String message, Throwable cause) {
        super(HttpStatus.BAD_GATEWAY, message, cause);
    }
}
