package com.jan.reservas.pista;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PistaService
{
    private final PistaRepository repository;

    public PistaService(PistaRepository pistaRepository)
    {
        this.repository = pistaRepository;
    }

    public List<PistaRespuesta> listar()
    {
        return repository.findAllByOrderByNombre().stream().map(p -> new PistaRespuesta(p.getId(), p.getNombre(), p.getDeporte().getNombre())).toList();
    }

    public Pista getPistaById(Long idPista)
    {
        return repository.findById(idPista).orElse(null);
    }

    public Pista getPistaByIdLock(Long idPista)
    {
        return repository.findWithLockById(idPista).orElse(null);
    }
}
