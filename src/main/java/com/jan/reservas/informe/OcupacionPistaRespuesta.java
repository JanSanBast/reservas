package com.jan.reservas.informe;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OcupacionPistaRespuesta(Long idPista, String nombrePista, LocalDate inicioSemana, LocalDate finSemana, BigDecimal porcentajeOcupacion)
{

}
