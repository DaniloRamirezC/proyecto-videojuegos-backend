package com.retrogaming.service_pedidos.dto;

public class DetallePedidoResponseDTO {
    private Long idDetalle;
    private Long videojuegoId;
    private Integer cantidad;

    public Long getIdDetalle() { 
        return idDetalle; 
    }
    public void setIdDetalle(Long idDetalle) { 
        this.idDetalle = idDetalle; 
    }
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
