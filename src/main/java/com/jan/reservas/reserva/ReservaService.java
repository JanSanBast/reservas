package com.jan.reservas.reserva;

import com.jan.reservas.comun.excepciones.NoEncontradoException;
import com.jan.reservas.comun.excepciones.PeticionNoValidaException;
import com.jan.reservas.comun.excepciones.ReglaIncumplidaException;
import com.jan.reservas.comun.reglas.HorarioClub;
import com.jan.reservas.pista.Pista;
import com.jan.reservas.pista.PistaService;
import com.jan.reservas.socio.Socio;
import com.jan.reservas.socio.SocioService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaService
{
    private final ReservaRepository repository;

    private final SocioService socioService;

    private final PistaService pistaService;

    ReservaService(ReservaRepository reservaRepository, PistaService pistaService, SocioService socioService)
    {
        this.repository = reservaRepository;
        this.pistaService = pistaService;
        this.socioService = socioService;
    }

    @Transactional
    public ReservaRespuesta crear(CrearReservaPeticion peticion)
    {
        ReservaRespuesta reservaRespuesta = null;

        if (LocalDateTime.now().isAfter(peticion.inicio())) throw new PeticionNoValidaException("La reserva no puede ser anterior a la fecha actual");

        if (HorarioClub.validar(peticion.inicio(), peticion.minutos()))
        {
            Socio socio = socioService.getSocioByIdLock(peticion.idSocio());
            Pista pista = pistaService.getPistaByIdLock(peticion.idPista());

            if (socio == null) throw new NoEncontradoException(String.format("No existe el socio con id: %d", peticion.idSocio()));

            if (pista == null) throw new NoEncontradoException(String.format("No existe la pista con id: %d", peticion.idPista()));

            if (repository.existeSolapeConOtrasReservasConfirmadas(peticion.idPista(), peticion.inicio(), peticion.inicio().plusMinutes(peticion.minutos()))) throw new ReglaIncumplidaException("La reserva que se intenta crear se solapa con una ya creada");

            if (repository.getNumReservasConfirmadasBySocio(peticion.idSocio(), LocalDateTime.now()) > 1) throw new ReglaIncumplidaException(String.format("El socio %d ya tiene dos o más reservas futuras confirmadas", peticion.idSocio()));

            Reserva reserva = new Reserva(socio, pista, peticion.inicio(), peticion.inicio().plusMinutes(peticion.minutos()));
            repository.save(reserva);

            reservaRespuesta = new ReservaRespuesta(reserva.getId(), socio.getNombre(), pista.getNombre(), Reserva.EstadoReserva.CONFIRMADA, peticion.inicio(), peticion.inicio().plusMinutes(peticion.minutos()), LocalDateTime.now());
        }

        return reservaRespuesta;
    }

    @Transactional
    public ReservaRespuesta cancelar(Long idReserva)
    {
        Reserva reserva = repository.findById(idReserva).orElse(null);

        if (reserva == null) throw new NoEncontradoException(String.format("No existe la reserva con id: %d", idReserva));

        if (reserva.getEstadoReserva().getNombre().equals(Reserva.EstadoReserva.CANCELADA.getNombre()))
        {
            throw new ReglaIncumplidaException(String.format("No se puede cancelar la reserva %d. Esta en estado %s.", reserva.getId(), reserva.getEstadoReserva().getNombre()));
        }

        LocalDateTime limite = LocalDateTime.now().plusHours(24);

        if (limite.isAfter(reserva.getInicio())) throw new ReglaIncumplidaException(String.format("No se puede cancelar la reserva %d. Quedan menos de 24h para que empiece", idReserva));

        reserva.setEstadoReserva(Reserva.EstadoReserva.CANCELADA);

        return new ReservaRespuesta(reserva.getId(), reserva.getSocio().getNombre(), reserva.getPista().getNombre(), reserva.getEstadoReserva(), reserva.getInicio(), reserva.getFin(), reserva.getCreadaEn());
    }

    public List<ReservaRespuesta> listarReservasSocio(Long idSocio)
    {
        Socio socio = socioService.getSocioById(idSocio);

        if (socio == null) throw new NoEncontradoException(String.format("No existe el socio con id: %d", idSocio));

        return repository.findAllBySocioIdOrderByInicioAsc(idSocio).stream().map(r -> new ReservaRespuesta(r.getId(), r.getSocio().getNombre(), r.getPista().getNombre(), r.getEstadoReserva(), r.getInicio(), r.getFin(), r.getCreadaEn())).toList();
    }

    public List<Reserva> getReservasConfirmadasByPistaFechaOrderByFechaAsc(Long idPista, LocalDate fecha)
    {
        LocalDateTime inicio = LocalDateTime.of(fecha.getYear(), fecha.getMonth(), fecha.getDayOfMonth(), 0, 0, 0, 0);
        LocalDateTime fin = LocalDateTime.of(fecha.getYear(), fecha.getMonth(), fecha.getDayOfMonth(), 23, 59, 59, 999);

        return repository.getReservasConfirmadasByPistaInicioFin(idPista, inicio, fin);
    }
}
