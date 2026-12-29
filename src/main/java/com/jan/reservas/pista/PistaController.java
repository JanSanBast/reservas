package com.jan.reservas.pista;

import com.jan.reservas.disponibilidad.DisponibilidadRespuesta;
import com.jan.reservas.disponibilidad.DisponibilidadService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
public class PistaController
{
    private final PistaService pistaService;

    private final DisponibilidadService disponibilidadService;

    public PistaController(PistaService pistaService, DisponibilidadService disponibilidadService)
    {
        this.pistaService = pistaService;
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping("/pistas")
    public List<PistaRespuesta> listar()
    {
        return pistaService.listar();
    }

    @GetMapping("/pistas/{id}/disponibilidad")
    public DisponibilidadRespuesta listarDisponibilidadPistaFecha(@PathVariable Long id, @RequestParam LocalDate fecha)
    {
        return disponibilidadService.listarDisponibilidadPistaFecha(id, fecha);
    }
}
