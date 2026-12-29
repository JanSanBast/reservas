package com.jan.reservas.disponibilidad;

import com.jan.reservas.comun.excepciones.NoEncontradoException;
import com.jan.reservas.pista.Pista;
import com.jan.reservas.pista.PistaService;
import com.jan.reservas.reserva.Reserva;
import com.jan.reservas.reserva.ReservaService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DisponibilidadService
{
    private final PistaService pistaService;

    private final ReservaService reservaService;

    public DisponibilidadService(PistaService pistaService, ReservaService reservaService)
    {
        this.pistaService = pistaService;
        this.reservaService = reservaService;
    }

    public DisponibilidadRespuesta listarDisponibilidadPistaFecha(Long idPista, LocalDate fecha)
    {
        Pista pista = pistaService.getPistaById(idPista);

        if (pista == null) throw new NoEncontradoException(String.format("No existe la pista con id: %d", idPista));

        List<Reserva> reservasPista = reservaService.getReservasConfirmadasByPistaFechaOrderByFechaAsc(idPista, fecha);

        List<HuecoLibre> huecosLibres = CalculadorHuecosLibres.calcularHuecosDisponibles(fecha, reservasPista);

        return new DisponibilidadRespuesta(idPista, pista.getNombre(), fecha, huecosLibres);
    }
}
