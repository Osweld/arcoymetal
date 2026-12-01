package com.arcoymetal.arcobackend.identityaccess.internal.domain.exception;

public class CannotDeactivateOwnAccountException extends RuntimeException {

    public CannotDeactivateOwnAccountException() {
        super("No puedes desactivar ni bloquear tu propia cuenta.");
    }
}
