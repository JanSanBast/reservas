package com.jan.reservas.disponibilidad;

import com.jan.reservas.TestcontainersConfiguration;
import com.jan.reservas.comun.excepciones.NoEncontradoException;
import com.jan.reservas.deporte.Deporte;
import com.jan.reservas.deporte.DeporteRepository;
import com.jan.reservas.pista.Pista;
import com.jan.reservas.pista.PistaRepository;
import com.jan.reservas.reserva.Reserva;
import com.jan.reservas.reserva.ReservaRepository;
import com.jan.reservas.socio.Socio;
import com.jan.reservas.socio.SocioRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class DisponibilidadServiceTest
{
    private static final LocalDate FECHA_TEST = LocalDate.of(2030, 1, 15);

    @Autowired
    private DisponibilidadService disponibilidadService;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PistaRepository pistaRepository;

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private DeporteRepository deporteRepository;

    Deporte deporte;

    Pista pista1;

    Pista pista2;

    Socio socio;

    @BeforeEach
    void setUpDatos()
    {
        deporte = new Deporte();
        deporte.setNombre("Deporte de prueba");
        deporteRepository.save(deporte);

        pista1 = crearPista("Pista1 de prueba");
        pista2 = crearPista("Pista2 de prueba");

        socio = new Socio();
        socio.setNombre("Ejemplo");
        socio.setEmail("ejemplo@example.com");
        socio.setContrasena("no se usa");
        socioRepository.save(socio);
    }

    @Test
    void reservaCanceladaNoOcupaHueco()
    {
        Reserva reserva = reserva(pista1, hora(10, 0), 60);
        reserva.setEstadoReserva(Reserva.EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);

        DisponibilidadRespuesta respuesta = disponibilidadService.listarDisponibilidadPistaFecha(pista1.getId(), FECHA_TEST);

        assertThat(respuesta.huecosLibres()).containsExactly(
                new HuecoLibre(hora(8, 0), hora(22, 0))
        );
    }

    @Test
    void reservaDeOtraPistaNoOcupaHueco()
    {
        Reserva reserva = reserva(pista2, hora(10, 0), 60);
        reservaRepository.save(reserva);

        DisponibilidadRespuesta respuesta = disponibilidadService.listarDisponibilidadPistaFecha(pista1.getId(), FECHA_TEST);

        assertThat(respuesta.huecosLibres()).containsExactly(
                new HuecoLibre(hora(8, 0), hora(22, 0))
        );
    }

    @Test
    void reservaDeOtroDiaNoOcupaHueco()
    {
        Reserva reserva = reserva(pista1, hora(10, 0).plusDays(1), 60);
        reservaRepository.save(reserva);

        DisponibilidadRespuesta respuesta = disponibilidadService.listarDisponibilidadPistaFecha(pista1.getId(), FECHA_TEST);

        assertThat(respuesta.huecosLibres()).containsExactly(
                new HuecoLibre(hora(8, 0), hora(22, 0))
        );
    }

    @Test
    void ordenaLasReservasPorHora()
    {
        Reserva reserva = reserva(pista1, hora(15, 0), 60);
        reservaRepository.save(reserva);

        Reserva reserva2 = reserva(pista1, hora(10, 0), 60);
        reservaRepository.save(reserva2);

        DisponibilidadRespuesta respuesta = disponibilidadService.listarDisponibilidadPistaFecha(pista1.getId(), FECHA_TEST);

        assertThat(respuesta.huecosLibres()).containsExactly(
                new HuecoLibre(hora(8, 0), hora(10, 0)),
                new HuecoLibre(hora(11, 0), hora(15, 0)),
                new HuecoLibre(hora(16, 0), hora(22, 0))
        );
    }

    @Test
    void rechazaPistaQueNoExiste()
    {
        Pista pista = new Pista();
        pista.setId(-1L);

        assertThatThrownBy(() -> disponibilidadService.listarDisponibilidadPistaFecha(pista.getId(), FECHA_TEST)).isInstanceOf(NoEncontradoException.class).hasMessageContaining(String.format("No existe la pista con id: %d", pista.getId()));
    }

    private Pista crearPista(String nombre)
    {
        Pista nueva = new Pista();
        nueva.setNombre(nombre);
        nueva.setDeporte(deporte);
        return pistaRepository.save(nueva);
    }

    private Reserva reserva(Pista pista, LocalDateTime inicio, int duracion)
    {
        return new Reserva(socio, pista, inicio, inicio.plusMinutes(duracion));
    }

    private LocalDateTime hora(int hora, int minuto)
    {
        return FECHA_TEST.atTime(hora, minuto);
    }
}
