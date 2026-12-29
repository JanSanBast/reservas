package com.jan.reservas.socio;

import com.jan.reservas.reserva.ReservaRespuesta;
import com.jan.reservas.reserva.ReservaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SocioController
{
    private final SocioService socioService;

    private final ReservaService reservaService;

    public SocioController(SocioService socioService, ReservaService reservaService)
    {
        this.socioService = socioService;
        this.reservaService = reservaService;
    }

    @GetMapping("/socios")
    public List<SocioRespuesta> listar()
    {
        return socioService.listar();
    }

    @GetMapping("/socios/{id}/reservas")
    public List<ReservaRespuesta> listarReservasSocio(@PathVariable Long id)
    {
        return reservaService.listarReservasSocio(id);
    }
}
