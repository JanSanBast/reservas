package com.jan.reservas.reserva;

import com.jan.reservas.seguridad.SocioAutenticado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ReservaController
{
    private final ReservaService service;

    ReservaController(ReservaService reservaService)
    {
        this.service = reservaService;
    }

    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaRespuesta crear(@AuthenticationPrincipal SocioAutenticado usuario, @Valid @RequestBody CrearReservaPeticion peticion)
    {
        return service.crear(usuario.getId(), peticion);
    }

    @PostMapping("/reservas/{id}/cancelacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ReservaRespuesta cancelar(@PathVariable Long id)
    {
        return service.cancelar(id);
    }

    @GetMapping("/reservas/mias")
    public List<ReservaRespuesta> listarMias(@AuthenticationPrincipal SocioAutenticado usuario)
    {
        return service.listarReservasSocio(usuario.getId());
    }
}
