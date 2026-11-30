package com.retrogaming.service_catalogo.repository;

import com.retrogaming.service_catalogo.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNombreCategoriaIgnoreCase(String nombreCategoria);
}