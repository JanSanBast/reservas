package com.jan.reservas.deporte;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeporteService
{
    private final DeporteRepository repository;

    public DeporteService(DeporteRepository deporteRepository)
    {
        this.repository = deporteRepository;
    }

    public List<DeporteRespuesta> listar()
    {
        return repository.findAllByOrderByNombre().stream().map(d -> new DeporteRespuesta(d.getId(), d.getNombre())).toList();
    }
}
