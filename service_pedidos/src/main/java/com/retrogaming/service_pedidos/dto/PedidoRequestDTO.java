package com.retrogaming.service_pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class PedidoRequestDTO {

    @NotNull(message = "El usuarioId es obligatorio")
    private Long usuarioId;

    @NotBlank(message = "La dirección de envío es obligatoria")
    private String direccionEnvio;

    private String estado;

    @NotEmpty(message = "El pedido debe tener al menos un detalle")
    @Valid
    private List<DetallePedidoRequestDTO> detalles;

    public Long getUsuarioId() { 
        return usuarioId; 
    }
    public void setUsuarioId(Long usuarioId) { 
        this.usuarioId = usuarioId; 
    }
    public String getDireccionEnvio() { 
        return direccionEnvio; 
    }
    public void setDireccionEnvio(String direccionEnvio) { 
        this.direccionEnvio = direccionEnvio; 
    }
    public String getEstado() { 
        return estado; 
    }
    public void setEstado(String estado) { 
        this.estado = estado; 
    }
    public List<DetallePedidoRequestDTO> getDetalles() { 
        return detalles; 
    }
    public void setDetalles(List<DetallePedidoRequestDTO> detalles) { 
        this.detalles = detalles; 
    }
}
