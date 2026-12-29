package com.jan.reservas.comun.excepciones;

public class PeticionNoValidaException extends RuntimeException {
    public PeticionNoValidaException(String message) {
        super(message);
    }
}
