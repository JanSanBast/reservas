package com.jan.reservas.socio;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SocioController
{
    private final SocioService service;

    public SocioController(SocioService socioService)
    {
        this.service = socioService;
    }

    @GetMapping("/socios")
    public List<SocioRespuesta> listar()
    {
        return service.listar();
    }
}
