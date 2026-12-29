package com.jan.reservas.informe;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
public class InformeController
{
    private final InformeService informeService;

    InformeController(InformeService informeService)
    {
        this.informeService = informeService;
    }

    @GetMapping("/informes/ocupacion")
    public List<OcupacionPistaRespuesta> listarOcupacion(@RequestParam LocalDate fechaInicio, @RequestParam LocalDate fechaFin)
    {
        return informeService.listarOcupacion(fechaInicio, fechaFin);
    }
}
