package com.jan.reservas.informe;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface OcupacionPistaProjection
{
    Long getIdPista();

    String getNombrePista();

    LocalDate getInicioSemana();

    LocalDate getFinSemana();

    BigDecimal getPorcentajeOcupacion();
}
