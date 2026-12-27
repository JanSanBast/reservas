package com.jan.reservas.pista;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PistaController
{
    private final PistaService service;

    public PistaController(PistaService pistaService)
    {
        this.service = pistaService;
    }

    @GetMapping("/pistas")
    public List<PistaRespuesta> listar()
    {
        return service.listar();
    }
}
