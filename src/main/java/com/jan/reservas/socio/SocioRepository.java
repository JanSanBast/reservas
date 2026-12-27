package com.jan.reservas.socio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SocioRepository extends JpaRepository<Socio, Long>
{
    List<Socio> findAllByOrderByNombre();
}
