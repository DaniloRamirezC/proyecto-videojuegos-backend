package com.retrogaming.service_contacto.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
        String nombreContacto,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Debes ingresar un correo válido")
        @Size(max = 180, message = "El correo no puede superar 180 caracteres")
        String emailContacto,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 5000, message = "El mensaje no puede superar 5000 caracteres")
        String mensaje
) {}
