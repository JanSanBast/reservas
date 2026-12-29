package com.jan.reservas.comun.reglas;

import com.jan.reservas.comun.excepciones.PeticionNoValidaException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;

class HorarioClubTest
{
    @Test
    void aceptaUnaReservaQueTerminaJustoAlCierre()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 21, 0, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).doesNotThrowAnyException();
    }

    @Test
    void rechazaUnaReservaQueTerminaDespuesDelCierre()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 21, 0, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 90)).isInstanceOf(PeticionNoValidaException.class);
    }

    @Test
    void aceptaUnaReservaQueEmpiezaJustoALaAbertura()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 8, 0, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 90)).doesNotThrowAnyException();
    }

    @Test
    void rechazaUnaReservaQueEmpiezaAntesDeLaApertura()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 7, 0, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).isInstanceOf(PeticionNoValidaException.class);
    }

    @Test
    void aceptaUnaReservaAYMedia()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 10, 30, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).doesNotThrowAnyException();
    }

    @Test
    void aceptaUnaReservaEnPunto()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 10, 0, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).doesNotThrowAnyException();
    }

    @Test
    void rechazaUnaReservaAYCuarto()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 10, 15, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).isInstanceOf(PeticionNoValidaException.class);
    }

    @Test
    void rechazaUnaReservaAMenosCuarto()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 10, 45, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).isInstanceOf(PeticionNoValidaException.class);
    }

    @Test
    void rechazaDuracionDe45()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 10, 30, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 45)).isInstanceOf(PeticionNoValidaException.class);
    }

    @Test
    void rechazaEmpezarMediaNoche()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 0, 0, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).isInstanceOf(PeticionNoValidaException.class);
    }

    @Test
    void rechazaAcabarMediaNoche()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 22, 30, 0, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 90)).isInstanceOf(PeticionNoValidaException.class);
    }

    @Test
    void rechazaReservaConSegundos()
    {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 15, 10, 30, 30, 0);

        assertThatCode(() -> HorarioClub.validar(inicio, 60)).isInstanceOf(PeticionNoValidaException.class);
    }
}
