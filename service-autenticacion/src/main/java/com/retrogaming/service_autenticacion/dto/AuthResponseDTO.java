package com.retrogaming.service_autenticacion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
public class AuthResponseDTO {

    private String token;
    private Long idUsuario;
    private String nombre;
    private String email;
    private String rol;
}
