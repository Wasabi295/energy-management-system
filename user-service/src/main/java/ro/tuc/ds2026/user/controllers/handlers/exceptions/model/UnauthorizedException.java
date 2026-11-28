package ro.tuc.ds2026.user.controllers.handlers.exceptions.model;

import org.springframework.http.HttpStatus;

import java.util.ArrayList;

public class UnauthorizedException extends CustomException {
    private static final String MESSAGE = "Invalid username or password!";
    private static final HttpStatus httpStatus = HttpStatus.UNAUTHORIZED;

    public UnauthorizedException(String resource) {
        super(MESSAGE, httpStatus, resource, new ArrayList<>());
    }
}
