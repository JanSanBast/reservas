package com.jan.reservas.comun.reglas;

import com.jan.reservas.comun.excepciones.PeticionNoValidaException;

import java.time.LocalDateTime;

public class HorarioClub
{
    public static final int HORA_APERTURA = 8;

    public static final int HORA_CIERRE = 22;

    public static boolean validar(LocalDateTime inicio, int duracion)
    {
        LocalDateTime inicioClub = LocalDateTime.of(inicio.getYear(), inicio.getMonth(), inicio.getDayOfMonth(), HORA_APERTURA, 0, 0, 0);
        LocalDateTime cierreClub = LocalDateTime.of(inicio.getYear(), inicio.getMonth(), inicio.getDayOfMonth(), HORA_CIERRE, 0, 0, 0);

        if (inicio.isBefore(inicioClub)) throw new PeticionNoValidaException(String.format("La reserva no puede comenzar antes de las %d:00", HORA_APERTURA));

        if (inicio.isAfter(cierreClub)) throw new PeticionNoValidaException(String.format("La reserva no puede comenzar después de las %d:00", HORA_CIERRE));

        if (inicio.getMinute() % 30 != 0 || inicio.getSecond() != 0 || inicio.getNano() != 0) throw new PeticionNoValidaException("La reserva no puede empezar en una hora que no sea en punto o a y media");

        if (duracion != 60 && duracion != 90) throw new PeticionNoValidaException("La duración de la reserva no puede ser distinta de 60 o 90 minutos");

        LocalDateTime finReserva = inicio.plusMinutes(duracion);

        if (finReserva.isAfter(cierreClub)) throw new PeticionNoValidaException(String.format("La reserva no puede acabar más alla de las %d:00", HORA_CIERRE));

        return true;
    }
}
