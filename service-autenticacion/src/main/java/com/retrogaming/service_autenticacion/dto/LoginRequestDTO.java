package com.retrogaming.service_autenticacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data 
public class LoginRequestDTO {

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválid")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    private String contrasena;
}
