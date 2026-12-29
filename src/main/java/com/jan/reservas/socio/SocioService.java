package com.jan.reservas.socio;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SocioService
{
    private final SocioRepository repository;

    public SocioService(SocioRepository socioRepository)
    {
        this.repository = socioRepository;
    }

    public List<SocioRespuesta> listar()
    {
        return repository.findAllByOrderByNombre().stream().map(s -> new SocioRespuesta(s.getId(), s.getNombre(), s.getEmail())).toList();
    }

    public Socio getSocioById(Long idSocio)
    {
        return repository.findById(idSocio).orElse(null);
    }

    public Socio getSocioByIdLock(Long idSocio)
    {
        return repository.findWithLockById(idSocio).orElse(null);
    }
}
