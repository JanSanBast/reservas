package com.jan.reservas.seguridad;

import com.jan.reservas.socio.SocioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class SocioUserDetailsService implements UserDetailsService
{
    private final SocioRepository socioRepository;

    SocioUserDetailsService(SocioRepository repository)
    {
        this.socioRepository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
    {
        return socioRepository.findByEmail(email).map(SocioAutenticado::new).orElseThrow(() -> new UsernameNotFoundException("No existe el usuario"));
    }
}
