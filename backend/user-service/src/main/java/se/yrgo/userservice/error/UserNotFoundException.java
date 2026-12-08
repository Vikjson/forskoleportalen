package se.yrgo.userservice.error;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends BusinessException {
    public UserNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "User not found",
                message);
    }
}
