package com.jan.reservas.reserva;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
    public ReservaRespuesta crear(@Valid @RequestBody CrearReservaPeticion peticion)
    {
        return service.crear(peticion);
    }

    @PostMapping("/reservas/{id}/cancelacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ReservaRespuesta cancelar(@PathVariable Long id)
    {
        return service.cancelar(id);
    }
}
