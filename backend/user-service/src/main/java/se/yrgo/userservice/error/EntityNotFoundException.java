package se.yrgo.userservice.error;

import org.springframework.http.HttpStatus;

public class EntityNotFoundException extends BusinessException {
    public EntityNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "Entity not found",
                message);
    }
}
