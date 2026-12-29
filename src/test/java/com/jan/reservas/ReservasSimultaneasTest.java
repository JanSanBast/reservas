package com.jan.reservas;

import com.jan.reservas.reserva.CrearReservaPeticion;
import com.jan.reservas.reserva.ReservaRepository;
import com.jan.reservas.reserva.ReservaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
public class ReservasSimultaneasTest
{
    private static final LocalDateTime HORA_TEST = LocalDate.now().plusDays(7).atTime(10, 0);

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private ReservaRepository reservaRepository;

    @BeforeEach
    @AfterEach
    void limpiar()
    {
        reservaRepository.deleteAll();
    }

    @RepeatedTest(50)
    void soloEntraUnaDeDosReservasSimultaneas() throws Exception
    {
        LocalDateTime inicio = HORA_TEST;
        var salida = new CountDownLatch(1);

        try (var hilos = Executors.newFixedThreadPool(2))
        {
            var ana = hilos.submit(intento(salida, 1L, inicio));
            var bea = hilos.submit(intento(salida, 2L, inicio));
            salida.countDown();

            assertThat(List.of(ana.get(), bea.get())).containsExactlyInAnyOrder(true, false);
        }

        assertThat(reservaRepository.count()).isEqualTo(1);
    }

    @RepeatedTest(50)
    void socioNoSuperaElLimiteConReservasSimultaneas() throws Exception
    {
        LocalDateTime inicio = HORA_TEST;
        reservaService.crear(new CrearReservaPeticion(1L, 1L, inicio.minusDays(1), 60));

        var salida = new CountDownLatch(1);
        try (var hilos = Executors.newFixedThreadPool(2))
        {
            var primeraReserva = hilos.submit(intento(salida, 1L, inicio));
            var segundaReserva = hilos.submit(intento(salida, 1L, inicio.plusDays(1)));
            salida.countDown();

            assertThat(List.of(primeraReserva.get(), segundaReserva.get())).containsExactlyInAnyOrder(true, false);
        }

        assertThat(reservaRepository.count()).isEqualTo(2);
    }

    private Callable<Boolean> intento(CountDownLatch salida, Long idSocio, LocalDateTime inicio)
    {
        return () ->
        {
            salida.await();
            try
            {
                reservaService.crear(new CrearReservaPeticion(1L, idSocio, inicio, 60));
                return true;
            }
            catch (RuntimeException e)
            {
                return false;
            }
        };
    }
}
