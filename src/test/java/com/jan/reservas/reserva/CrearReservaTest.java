package com.jan.reservas.reserva;

import com.jan.reservas.comun.excepciones.NoEncontradoException;
import com.jan.reservas.comun.excepciones.PeticionNoValidaException;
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
import com.jan.reservas.TestcontainersConfiguration;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CrearReservaTest
{
    private static final LocalDateTime HORA_TEST = LocalDate.now().plusDays(7).atTime(10, 0, 0, 0);

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private PistaRepository pistaRepository;

    @Autowired
    private DeporteRepository deporteRepository;

    private Pista pista;

    private Socio silvia;

    private Socio jose;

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

        silvia = crearSocio("Silvia");
        jose = crearSocio("Jose");
    }

    @Test
    void rechazaReservaConSolape()
    {
        reservaRepository.save(new Reserva(silvia, pista, HORA_TEST, HORA_TEST.plusMinutes(60)));

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST.plusMinutes(30), 60);

        assertThatThrownBy(() -> reservaService.crear(jose.getId(), peticion)).isInstanceOf(ReglaIncumplidaException.class).hasMessageContaining("La reserva que se intenta crear se solapa con una ya creada");
    }

    @Test
    void aceptaDosReservasSeguidas()
    {
        reservaRepository.save(new Reserva(silvia, pista, HORA_TEST, HORA_TEST.plusMinutes(60)));

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST.plusMinutes(60), 60);

        assertThatCode(() -> reservaService.crear( jose.getId(), peticion)).doesNotThrowAnyException();
    }

    @Test
    void aceptaReservaEnHuecoDeUnaCancelada()
    {
        Reserva reserva = new Reserva(silvia, pista, HORA_TEST, HORA_TEST.plusMinutes(60));
        reserva.setEstadoReserva(Reserva.EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST, 60);

        assertThatCode(() -> reservaService.crear(jose.getId(), peticion)).doesNotThrowAnyException();
    }

    @Test
    void rechazaTerceraReservaSocio()
    {
        reservaRepository.save(new Reserva(silvia, pista, HORA_TEST.plusDays(2), HORA_TEST.plusDays(2).plusMinutes(60)));
        reservaRepository.save(new Reserva(silvia, pista, HORA_TEST.plusDays(1), HORA_TEST.plusDays(1).plusMinutes(60)));

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST, 90);

        assertThatThrownBy(() -> reservaService.crear(silvia.getId(), peticion)).isInstanceOf(ReglaIncumplidaException.class).hasMessageContaining(String.format("El socio %d ya tiene dos o más reservas futuras confirmadas", silvia.getId()));
    }

    @Test
    void aceptaTerceraReservaSocioSiUnaEsCancelada()
    {
        Reserva reserva = new Reserva(silvia, pista, HORA_TEST, HORA_TEST.plusMinutes(60));
        reserva.setEstadoReserva(Reserva.EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);

        reservaRepository.save(new Reserva(silvia, pista, HORA_TEST.plusDays(1), HORA_TEST.plusDays(1).plusMinutes(60)));

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST.plusDays(2), 90);

        assertThatCode(() -> reservaService.crear(silvia.getId(), peticion)).doesNotThrowAnyException();
    }

    @Test
    void aceptaReservaSiLasAnterioresYaHanPasado()
    {
        reservaRepository.save(new Reserva(silvia, pista, LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(2).plusMinutes(60)));
        reservaRepository.save(new Reserva(silvia, pista, LocalDateTime.now().minusDays(1), LocalDateTime.now().minusDays(1).plusMinutes(60)));

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST, 90);

        assertThatCode(() -> reservaService.crear(silvia.getId(), peticion)).doesNotThrowAnyException();
    }

    @Test
    void rechazaReservaPasada()
    {
        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), LocalDateTime.now().minusDays(1), 60);

        assertThatThrownBy(() -> reservaService.crear(jose.getId(), peticion)).isInstanceOf(PeticionNoValidaException.class).hasMessageContaining("La reserva no puede ser anterior a la fecha actual");
    }

    @Test
    void rechazaReservaConPistaQueNoExiste()
    {
        Pista pista = new Pista();
        pista.setId(-1L);

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST.plusMinutes(60), 60);

        assertThatThrownBy(() -> reservaService.crear(jose.getId(), peticion)).isInstanceOf(NoEncontradoException.class).hasMessageContaining(String.format("No existe la pista con id: %d", pista.getId()));
    }

    @Test
    void rechazaReservaConSocioQueNoExiste()
    {
        Socio socio = new Socio();
        socio.setId(-1L);

        CrearReservaPeticion peticion = new CrearReservaPeticion(pista.getId(), HORA_TEST.plusMinutes(60), 60);

        assertThatThrownBy(() -> reservaService.crear(socio.getId(), peticion)).isInstanceOf(NoEncontradoException.class).hasMessageContaining(String.format("No existe el socio con id: %d", socio.getId()));
    }

    private Socio crearSocio(String nombre)
    {
        Socio socio = new Socio();
        socio.setNombre(nombre);
        socio.setEmail(nombre.toLowerCase() + "@example.com");
        socio.setContrasena("no se usa");

        return socioRepository.save(socio);
    }
}
