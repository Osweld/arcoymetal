package com.arcoymetal.arcobackend.identityaccess.internal.domain.exception;

public class CannotResetOwnPasswordException extends RuntimeException {

    public CannotResetOwnPasswordException() {
        super("Para cambiar tu propia contraseña utiliza la sección de Configuración de tu cuenta.");
    }
}
