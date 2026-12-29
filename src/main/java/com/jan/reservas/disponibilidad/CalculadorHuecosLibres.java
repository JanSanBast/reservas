package com.jan.reservas.disponibilidad;

import com.jan.reservas.comun.reglas.HorarioClub;
import com.jan.reservas.reserva.Reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CalculadorHuecosLibres
{
    public static List<HuecoLibre> calcularHuecosDisponibles(LocalDate fecha, List<Reserva> reservasPista)
    {
        List<HuecoLibre> huecosLibres = new ArrayList<>();

        LocalDateTime libreDesde = fecha.atTime(HorarioClub.HORA_APERTURA, 0, 0, 0);

        for (Reserva reserva : reservasPista)
        {
            LocalDateTime inicioReserva = reserva.getInicio();

            if (inicioReserva.isAfter(libreDesde.plusMinutes(30)))
            {
                LocalDateTime finHueco = fecha.atTime(inicioReserva.getHour(), inicioReserva.getMinute(), 0, 0);

                HuecoLibre huecoLibre = new HuecoLibre(libreDesde, finHueco);
                huecosLibres.add(huecoLibre);
            }

            libreDesde = reserva.getFin();
        }

        LocalDateTime ultimaReserva = fecha.atTime(HorarioClub.HORA_CIERRE - 1, 30, 0, 0);
        if (libreDesde.isBefore(ultimaReserva))
        {
            HuecoLibre ultimoHueco = new HuecoLibre(libreDesde, ultimaReserva.plusMinutes(30));
            huecosLibres.add(ultimoHueco);
        }

        return huecosLibres;
    }
}
