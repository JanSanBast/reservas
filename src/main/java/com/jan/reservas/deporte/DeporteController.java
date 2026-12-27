package com.jan.reservas.deporte;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DeporteController
{
    private DeporteService service;

    public DeporteController(DeporteService deporteService)
    {
        this.service = deporteService;
    }

    @GetMapping("/deportes")
    List<DeporteRespuesta> listar()
    {
        return service.listar();
    }
}
