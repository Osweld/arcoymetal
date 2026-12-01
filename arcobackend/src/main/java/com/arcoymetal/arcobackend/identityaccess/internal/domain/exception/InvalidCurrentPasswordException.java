package com.arcoymetal.arcobackend.identityaccess.internal.domain.exception;

public class InvalidCurrentPasswordException extends RuntimeException {

    public InvalidCurrentPasswordException() {
        super("La contraseña actual es incorrecta.");
    }
}
