package com.jan.reservas.informe;

import com.jan.reservas.comun.excepciones.PeticionNoValidaException;
import com.jan.reservas.comun.reglas.HorarioClub;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
public class InformeService
{
    private final InformeRepository informeRepository;

    InformeService(InformeRepository informeRepository)
    {
        this.informeRepository = informeRepository;
    }

    public List<OcupacionPistaRespuesta> listarOcupacion(LocalDate inicioSemana, LocalDate finSemana)
    {
        if (inicioSemana.isAfter(finSemana)) throw new PeticionNoValidaException("La fecha de inicio no puede ser posterior a la fecha final");

        List<OcupacionPistaProjection> projectionList = new ArrayList<>();

        LocalDateTime inicioIntervalo = inicioSemana.atTime(HorarioClub.HORA_APERTURA, 0, 0, 0);

        while (inicioIntervalo.isBefore(finSemana.atTime(HorarioClub.HORA_CIERRE, 0, 0, 0)))
        {
            LocalDateTime finIntervalo = getFinIntervalo(inicioIntervalo, finSemana);

            int diasSemana = Math.toIntExact(ChronoUnit.DAYS.between(inicioIntervalo.toLocalDate(), finIntervalo.toLocalDate())) + 1;

            List<OcupacionPistaProjection> result = informeRepository.getPorcentajeOcupacionPistasBySemana(inicioIntervalo, finIntervalo, diasSemana, HorarioClub.HORA_APERTURA, HorarioClub.HORA_CIERRE);
            projectionList.addAll(result);

            inicioIntervalo = finIntervalo.plusDays(1).withHour(HorarioClub.HORA_APERTURA);
        }

        return projectionList.stream().map(p -> new OcupacionPistaRespuesta(p.getIdPista(), p.getNombrePista(), p.getInicioSemana(), p.getFinSemana(), p.getPorcentajeOcupacion())).toList();
    }

    private LocalDateTime getFinIntervalo(LocalDateTime inicio, LocalDate finSemana)
    {
        LocalDateTime proximoDomingo = inicio.toLocalDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).atTime(HorarioClub.HORA_CIERRE, 0, 0, 0);
        LocalDateTime finSemanaHora = finSemana.atTime(HorarioClub.HORA_CIERRE, 0, 0, 0);

        boolean proximoDomingoMenor = proximoDomingo.isBefore(finSemanaHora);

        return proximoDomingoMenor ? proximoDomingo : finSemanaHora;
    }
}
