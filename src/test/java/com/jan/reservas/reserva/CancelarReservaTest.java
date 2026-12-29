package com.jan.reservas.reserva;

import com.jan.reservas.TestcontainersConfiguration;
import com.jan.reservas.comun.excepciones.NoEncontradoException;
import com.jan.reservas.comun.excepciones.ReglaIncumplidaException;
import com.jan.reservas.deporte.Deporte;
import com.jan.reservas.deporte.DeporteRepository;
import com.jan.reservas.pista.Pista;
import com.jan.reservas.pista.PistaRepository;
import com.jan.reservas.socio.Socio;
import com.jan.reservas.socio.SocioRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CancelarReservaTest
{
    private static final LocalDateTime HORA_TEST = LocalDateTime.now();

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private DeporteRepository deporteRepository;

    @Autowired
    private PistaRepository pistaRepository;

    @Autowired
    private SocioRepository socioRepository;

    Socio socio;

    Pista pista;

    @BeforeEach
    void setUpDatos()
    {
        Deporte deporte = new Deporte();
        deporte.setNombre("Deporte de prueba");
        deporteRepository.save(deporte);

        pista = new Pista();
        pista.setNombre("Pista de prueba");
        pista.setDeporte(deporte);
        pistaRepository.save(pista);

        socio = new Socio();
        socio.setNombre("Ejemplo");
        socio.setEmail("ejemplo@example.com");
        socio.setContrasena("no se usa");
        socioRepository.save(socio);
    }

    @Test
    void aceptaCancelacionAntes24h()
    {
        LocalDateTime inicio = HORA_TEST.plusHours(25);
        Reserva reserva = reservaRepository.save(new Reserva(socio, pista, inicio, inicio.plusMinutes(60)));

        assertThatCode(() -> reservaService.cancelar(reserva.getId())).doesNotThrowAnyException();
        assertThat(reserva.getEstadoReserva()).isEqualTo(Reserva.EstadoReserva.CANCELADA);
    }

    @Test
    void rechazaCancelacionDespues24h()
    {
        LocalDateTime inicio = HORA_TEST.plusHours(24).minusMinutes(1);
        Reserva reserva = reservaRepository.save(new Reserva(socio, pista, inicio, inicio.plusMinutes(60)));

        assertThatThrownBy(() -> reservaService.cancelar(reserva.getId())).isInstanceOf(ReglaIncumplidaException.class).hasMessageContaining(String.format("No se puede cancelar la reserva %d. Quedan menos de 24h para que empiece", reserva.getId()));
        assertThat(reserva.getEstadoReserva()).isEqualTo(Reserva.EstadoReserva.CONFIRMADA);
    }

    @Test
    void rechazaCancelacionDeUnaReservaCancelada()
    {
        LocalDateTime inicio = HORA_TEST.plusHours(25);
        Reserva reserva = new Reserva(socio, pista, inicio, inicio.plusMinutes(60));
        reserva.setEstadoReserva(Reserva.EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);

        assertThatThrownBy(() -> reservaService.cancelar(reserva.getId())).isInstanceOf(ReglaIncumplidaException.class).hasMessageContaining(String.format("No se puede cancelar la reserva %d. Esta en estado %s.", reserva.getId(), reserva.getEstadoReserva().getNombre()));
    }

    @Test
    void rechazaCancelacionDeUnaReservaQueNoExiste()
    {
        Reserva reserva = new Reserva();
        reserva.setId(-1L);

        assertThatThrownBy(() -> reservaService.cancelar(reserva.getId())).isInstanceOf(NoEncontradoException.class).hasMessageContaining(String.format("No existe la reserva con id: %d", reserva.getId()));
    }
}
