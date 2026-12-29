package com.jan.reservas.reserva;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CrearReservaPeticion(@NotNull Long idPista, @NotNull Long idSocio, @NotNull LocalDateTime inicio, int minutos)
{

}
