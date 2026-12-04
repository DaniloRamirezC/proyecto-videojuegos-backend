package com.retrogaming.service_pedidos.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "detalle_pedido")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long idDetalle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @Column(name = "videojuego_id", nullable = false)
    private Long videojuegoId;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    public Long getIdDetalle() { 
        return idDetalle; 
    }
    public void setIdDetalle(Long idDetalle) { 
        this.idDetalle = idDetalle; 
    }
    public Pedido getPedido() { 
        return pedido; 
    }
    public void setPedido(Pedido pedido) { 
        this.pedido = pedido; 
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
