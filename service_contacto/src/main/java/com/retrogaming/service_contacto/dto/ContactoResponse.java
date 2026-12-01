package com.retrogaming.service_contacto.dto;

import com.retrogaming.service_contacto.entity.Contacto;

public record ContactoResponse(
        Long idContacto,
        String nombreContacto,
        String emailContacto,
        String mensaje
) {
    public static ContactoResponse desdeEntidad(Contacto contacto) {
        return new ContactoResponse(
                contacto.getIdContacto(),
                contacto.getNombreContacto(),
                contacto.getEmailContacto(),
                contacto.getMensaje()
        );
    }
}
