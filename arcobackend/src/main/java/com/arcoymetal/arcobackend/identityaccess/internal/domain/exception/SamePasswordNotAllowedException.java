package com.arcoymetal.arcobackend.identityaccess.internal.domain.exception;

public class SamePasswordNotAllowedException extends RuntimeException {

    public SamePasswordNotAllowedException() {
        super("La nueva contraseña debe ser diferente a la contraseña actual.");
    }
}
