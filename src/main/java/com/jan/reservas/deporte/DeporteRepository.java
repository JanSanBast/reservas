package com.jan.reservas.deporte;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeporteRepository extends JpaRepository<Deporte, Long>
{
    List<Deporte> findAllByOrderByNombre();
}
