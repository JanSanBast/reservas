package com.jan.reservas.comun.excepciones;

public class ReglaIncumplidaException extends RuntimeException {
    public ReglaIncumplidaException(String message) {
        super(message);
    }
}
