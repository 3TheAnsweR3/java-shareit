package ru.practicum.shareit.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UserWithoutEmailException extends RuntimeException {
    public UserWithoutEmailException(String message) {
        super(message);
    }
}
