package com.retrogaming.service_pedidos.dto;
import java.time.LocalDateTime;
import java.util.List;

public class PedidoResponseDTO {
    private Long idPedido;
    private Long usuarioId;
    private LocalDateTime fechaPedido;
    private String estado;
    private Integer subtotal;
    private Integer total;
    private String direccionEnvio;
    private List<DetallePedidoResponseDTO> detalles;

    public Long getIdPedido() { 
        return idPedido; 
    }
    public void setIdPedido(Long idPedido) { 
        this.idPedido = idPedido; 
    }
    public Long getUsuarioId() { 
        return usuarioId; 
    }
    public void setUsuarioId(Long usuarioId) { 
        this.usuarioId = usuarioId; 
    }
    public LocalDateTime getFechaPedido() { 
        return fechaPedido; 
    }
    public void setFechaPedido(LocalDateTime fechaPedido) { 
        this.fechaPedido = fechaPedido; 
    }
    public String getEstado() { 
        return estado; 
    }
    public void setEstado(String estado) { 
        this.estado = estado; 
    }
    public Integer getSubtotal() { 
        return subtotal; 
    }
    public void setSubtotal(Integer subtotal) { 
        this.subtotal = subtotal; 
    }
    public Integer getTotal() { 
        return total; 
    }
    public void setTotal(Integer total) { 
        this.total = total; 
    }
    public String getDireccionEnvio() { 
        return direccionEnvio; 
    }
    public void setDireccionEnvio(String direccionEnvio) { 
        this.direccionEnvio = direccionEnvio; 
    }
    public List<DetallePedidoResponseDTO> getDetalles() { 
        return detalles; 
    }
    public void setDetalles(List<DetallePedidoResponseDTO> detalles) { 
        this.detalles = detalles; 
    }
}