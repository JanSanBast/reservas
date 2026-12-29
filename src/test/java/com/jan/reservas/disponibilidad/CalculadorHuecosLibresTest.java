package com.jan.reservas.disponibilidad;

import com.jan.reservas.reserva.Reserva;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadorHuecosLibresTest
{
    private static final LocalDate FECHA_TEST = LocalDate.of(2030, 1, 15);

    @Test
    void unaReservaEnMedioDejaUnHuecoAntesYOtroDespues()
    {
        List<Reserva> reservas = List.of(reserva(10, 0, 60));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(10, 0)),
                new HuecoLibre(hora(11, 0), hora(22, 0))
        );
    }

    @Test
    void sinReservasDejaUnSoloHueco()
    {
        List<Reserva> reservas = new ArrayList<>();

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(22, 0))
        );
    }

    @Test
    void reservaAlAbrirDejaSoloElHuecoPosterior()
    {
        List<Reserva> reservas = List.of(reserva(8,0, 60));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(9, 0), hora(22, 0))
        );
    }

    @Test
    void reservaAlCerrarDejaSoloElHuecoAnterior()
    {
        List<Reserva> reservas = List.of(reserva(20,30, 90));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(20, 30))
        );
    }

    @Test
    void reservasSeguidasNoDejanHuecoEntreEllas()
    {
        List<Reserva> reservas = List.of(reserva(9,0, 90), reserva(10, 30, 60));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(9, 0)),
                new HuecoLibre(hora(11, 30), hora(22,0))
        );
    }

    @Test
    void reservasSeparadasDejanHuecoEntreEllas()
    {
        List<Reserva> reservas = List.of(reserva(9,0, 90), reserva(11, 30, 60));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(9, 0)),
                new HuecoLibre(hora(10, 30), hora(11,30)),
                new HuecoLibre(hora(12, 30), hora(22,0))
        );
    }

    @Test
    void diaCompletoNoDejaHuecos()
    {
        List<Reserva> reservas = List.of(reserva(8,0, 90), reserva(9, 30, 90), reserva(11, 0, 90), reserva(12, 30, 90),
                reserva(14, 0, 90), reserva(15, 30, 90), reserva(17, 0, 90), reserva(18, 30, 90),
                reserva(20, 0, 90));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).isEmpty();
    }

    @Test
    void reservaQueAcabaAYMediaDejaHuecoDesdeLaMedia()
    {
        List<Reserva> reservas = List.of(reserva(9,0, 90));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(9, 0)),
                new HuecoLibre(hora(10, 30), hora(22,0))
        );
    }

    @Test
    void reservaQueEmpiezaAYMediaDejaHuecoHastaLaMedia()
    {
        List<Reserva> reservas = List.of(reserva(9,30, 90));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(9, 30)),
                new HuecoLibre(hora(11, 0), hora(22,0))
        );
    }

    @Test
    void descartaHuecoDeMenosDe60Minutos()
    {
        List<Reserva> reservas = List.of(reserva(20,0, 90));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(20, 0))
        );
    }

    @Test
    void descartaHUecoDeMenosDe60MinutosEntreDosReservas()
    {
        List<Reserva> reservas = List.of(reserva(10,0, 60), reserva(11,30, 60));

        List<HuecoLibre> huecos = CalculadorHuecosLibres.calcularHuecosDisponibles(FECHA_TEST, reservas);

        assertThat(huecos).containsExactly(
                new HuecoLibre(hora(8, 0), hora(10, 0)),
                new HuecoLibre(hora(12, 30), hora(22, 0))
        );
    }
    
    private Reserva reserva(int hora, int minuto, int duracion)
    {
        LocalDateTime inicio = hora(hora, minuto);
        return new Reserva(null, null, inicio, inicio.plusMinutes(duracion));
    }

    private LocalDateTime hora(int hora, int minuto)
    {
        return FECHA_TEST.atTime(hora, minuto);
    }
}
