package com.retrogaming.service_pedidos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class DetallePedidoRequestDTO {

    @NotNull(message = "El videojuegoId es obligatorio")
    private Long videojuegoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    public Long getVideojuegoId() { 
        return videojuegoId; 
    }
    public void setVideojuegoId(Long videojuegoId) { 
        this.videojuegoId = videojuegoId; 
    }
    public Integer getCantidad() { 
        return cantidad; 
    }
    public void setCantidad(Integer cantidad) { 
        this.cantidad = cantidad; 
    }
}
