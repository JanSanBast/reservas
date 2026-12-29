package com.jan.reservas.disponibilidad;

import java.time.LocalDate;
import java.util.List;

public record DisponibilidadRespuesta(Long idPista, String nombrePista, LocalDate fecha, List<HuecoLibre> huecosLibres)
{

}
