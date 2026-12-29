package com.jan.reservas.informe;

import com.jan.reservas.TestcontainersConfiguration;
import com.jan.reservas.comun.excepciones.PeticionNoValidaException;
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
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class InformeServiceTest
{
    private static final LocalDate LUNES = LocalDate.of(2030, 1, 14);

    private static final LocalDate MIERCOLES = LUNES.plusDays(2);

    private static final LocalDate DOMINGO = LUNES.plusDays(6);

    @Autowired
    private InformeService informeService;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PistaRepository pistaRepository;

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private DeporteRepository deporteRepository;

    private Deporte deporte;

    private Pista pista;

    private Pista otraPista;

    private Socio socio;

    @BeforeEach
    void setUpDatos()
    {
        deporte = new Deporte();
        deporte.setNombre("Deporte de prueba");
        deporteRepository.save(deporte);

        pista = crearPista("Pista de prueba");
        otraPista = crearPista("Otra pista de prueba");

        socio = new Socio();
        socio.setNombre("Ejemplo");
        socio.setEmail("ejemplo@example.com");
        socio.setContrasena("no se usa");
        socioRepository.save(socio);
    }

    // Lunes a domingo. Lunes 10:00, 90 min + miércoles 20:00, 60 min = 2.55
    @Test
    void calculaLaOcupacionDeUnaSemanaCompleta()
    {
        guardarReserva(pista, LUNES.atTime(10, 0 , 0, 0), 90);
        guardarReserva(pista, MIERCOLES.atTime(20, 0, 0, 0), 60);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, DOMINGO);

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("2.55");
    }

    // Lunes a domingo. Domingo 21:00, 60 min = 1.02
    @Test
    void cuentaLasReservasDelUltimoDia()
    {
        guardarReserva(pista, DOMINGO.atTime(21, 0, 0, 0), 60);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, DOMINGO);

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("1.02");
    }

    // Lunes a domingo. Una confirmada y una cancelada de 60 min = 1.02
    @Test
    void noCuentaLasReservasCanceladas()
    {
        guardarReserva(pista, MIERCOLES.atTime(21, 0, 0, 0), 60);
        guardarReservaCancelada(pista, LUNES.atTime(13, 30, 0, 0), 60);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, DOMINGO);

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("1.02");
    }

    // Lunes a domingo, sin reservas = 0
    @Test
    void pistaSinReservasSaleConCero()
    {
        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, DOMINGO);

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("0.00");
    }

    // Lunes a domingo. pista 60 min = 1.02, otraPista 90 min = 1.53
    @Test
    void separaLaOcupacionDeCadaPista()
    {
        guardarReserva(pista, MIERCOLES.atTime(21, 0, 0, 0), 60);
        guardarReserva(otraPista, DOMINGO.atTime(18, 0, 0, 0), 90);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, DOMINGO);

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("1.02");
        assertThat(ocupacion(informe, otraPista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("1.53");
    }

    // Lunes a domingo. 60 min dentro, otra el domingo anterior
    // y otra el lunes siguiente = 1.02
    @Test
    void noCuentaLasReservasFueraDelPeriodo()
    {
        guardarReserva(pista, MIERCOLES.atTime(17, 0, 0, 0), 60);
        guardarReserva(pista, DOMINGO.minusDays(7).atTime(8, 0, 0, 0), 60);
        guardarReserva(pista, LUNES.plusDays(7).atTime(13, 0, 0, 0), 60);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, DOMINGO);

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("1.02");
    }

    // Miércoles a domingo, 5 días. 60 min = 1.43
    @Test
    void semanaCortadaSeCalculaSobreSusDias()
    {
        guardarReserva(pista, DOMINGO.atTime(21, 0, 0, 0), 60);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(MIERCOLES, DOMINGO);

        assertThat(ocupacion(informe, pista, MIERCOLES).porcentajeOcupacion()).isEqualByComparingTo("1.43");
    }

    // Lunes a lunes, 1 día. 60 min = 7.14
    @Test
    void calculaLaOcupacionDeUnSoloDia()
    {
        guardarReserva(pista, LUNES.atTime(15, 0, 0, 0), 60);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, LUNES);

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("7.14");
    }

    // Lunes a DOMINGO.plusDays(3). 60 min la primera semana = 1.02,
    // 90 min la segunda, que solo tiene 3 días = 3.57
    @Test
    void devuelveUnaFilaPorSemana()
    {
        guardarReserva(pista, LUNES.atTime(15, 0, 0, 0), 60);
        guardarReserva(pista, DOMINGO.plusDays(2).atTime(8, 0, 0, 0), 90);

        List<OcupacionPistaRespuesta> informe = informeService.listarOcupacion(LUNES, DOMINGO.plusDays(3));

        assertThat(ocupacion(informe, pista, LUNES).porcentajeOcupacion()).isEqualByComparingTo("1.02");
        assertThat(ocupacion(informe, pista, LUNES.plusWeeks(1)).porcentajeOcupacion()).isEqualByComparingTo("3.57");
    }

    // desde DOMINGO hasta LUNES = PeticionNoValidaException
    @Test
    void rechazaUnPeriodoQueAcabaAntesDeEmpezar()
    {
        assertThatThrownBy(() -> informeService.listarOcupacion(DOMINGO, LUNES)).isInstanceOf(PeticionNoValidaException.class).hasMessageContaining("La fecha de inicio no puede ser posterior a la fecha final");
    }

    private OcupacionPistaRespuesta ocupacion(List<OcupacionPistaRespuesta> informe, Pista pista, LocalDate inicioSemana)
    {
        return informe.stream()
                .filter(o -> o.idPista().equals(pista.getId()) && o.inicioSemana().equals(inicioSemana))
                .findFirst()
                .orElseThrow(() -> new AssertionError(String.format("No sale %s en la semana del %s", pista.getNombre(), inicioSemana)));
    }

    private void guardarReserva(Pista pista, LocalDateTime inicio, int duracion)
    {
        reservaRepository.save(new Reserva(socio, pista, inicio, inicio.plusMinutes(duracion)));
    }

    private void guardarReservaCancelada(Pista pista, LocalDateTime inicio, int duracion)
    {
        Reserva reserva = new Reserva(socio, pista, inicio, inicio.plusMinutes(duracion));
        reserva.setEstadoReserva(Reserva.EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    private Pista crearPista(String nombre)
    {
        Pista nueva = new Pista();
        nueva.setNombre(nombre);
        nueva.setDeporte(deporte);
        return pistaRepository.save(nueva);
    }
}
