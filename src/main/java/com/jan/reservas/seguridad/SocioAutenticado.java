package com.jan.reservas.seguridad;

import com.jan.reservas.socio.Socio;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

public class SocioAutenticado extends User
{
    private final Long id;

    private final Socio.Rol rol;

    public SocioAutenticado(Socio socio)
    {
        super(socio.getEmail(), socio.getContrasena(), AuthorityUtils.createAuthorityList("ROLE_" + socio.getRol()));

        this.id = socio.getId();
        this.rol = socio.getRol();
    }

    public Long getId()
    {
        return id;
    }

    public boolean esAdmin()
    {
        return rol.equals(Socio.Rol.ADMIN);
    }
}
