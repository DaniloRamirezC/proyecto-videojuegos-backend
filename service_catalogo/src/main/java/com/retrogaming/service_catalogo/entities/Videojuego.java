package com.retrogaming.service_catalogo.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "videojuego")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Videojuego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_videojuego")
    private Long idVideojuego;

    @Column(name = "nombre_videojuego", nullable = false, length = 150)
    private String nombreVideojuego;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @Column(name = "precio", nullable = false)
    private Integer precio;

    @Column(name = "stock", nullable = false)
    private Integer stock;
}
