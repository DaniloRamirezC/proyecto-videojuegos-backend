package com.retrogaming.service_pedidos.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Long idPedido;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "fecha_pedido", nullable = false)
    private LocalDateTime fechaPedido;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    @Column(name = "subtotal", nullable = false)
    private Integer subtotal;

    @Column(name = "total", nullable = false)
    private Integer total;

    @Column(name = "direccion_envio", nullable = false)
    private String direccionEnvio;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DetallePedido> detalles = new ArrayList<>();

    public void addDetalle(DetallePedido detalle) {
        detalles.add(detalle);
        detalle.setPedido(this);
    }

    public void clearDetalles() {
        for (DetallePedido d : detalles) {
            d.setPedido(null);
        }
        detalles.clear();
    }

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
    public List<DetallePedido> getDetalles() { 
        return detalles; 
    }
    public void setDetalles(List<DetallePedido> detalles) { 
        this.detalles = detalles; 
    }
}
