package com.importease.proyecto.service;

/**
 * Validador de complejidad de contraseñas.
 * Requisitos mínimos para entorno empresarial.
 */
public class PasswordValidator {

    private static final int MIN_LENGTH = 8;

    /**
     * Valida que la contraseña cumpla requisitos mínimos de seguridad.
     * @return null si es válida, o un mensaje de error descriptivo.
     */
    public static String validate(String password) {
        if (password == null || password.isEmpty()) {
            return "La contraseña es obligatoria";
        }
        if (password.length() < MIN_LENGTH) {
            return "La contraseña debe tener al menos " + MIN_LENGTH + " caracteres";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "La contraseña debe contener al menos una letra mayúscula";
        }
        if (!password.matches(".*[a-z].*")) {
            return "La contraseña debe contener al menos una letra minúscula";
        }
        if (!password.matches(".*\\d.*")) {
            return "La contraseña debe contener al menos un número";
        }
        return null; // Válida
    }
}
