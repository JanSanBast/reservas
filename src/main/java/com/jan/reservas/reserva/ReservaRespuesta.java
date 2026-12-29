package com.jan.reservas.reserva;

import java.time.LocalDateTime;

public record ReservaRespuesta(Long id, String socio, String pista, Reserva.EstadoReserva estadoReserva, LocalDateTime inicio, LocalDateTime fin, LocalDateTime creadaEn)
{

}
