package com.retrogaming.service_catalogo.repository;

import com.retrogaming.service_catalogo.entities.Videojuego;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VideojuegoRepository extends JpaRepository<Videojuego, Long> {
    List<Videojuego> findByCategoriaIdCategoria(Long idCategoria);
}