package com.retrogaming.service_catalogo.dto;

public record VideojuegoResponseDTO(
        Long idVideojuego,
        String nombreVideojuego,
        Long idCategoria,
        String nombreCategoria,
        Integer precio,
        Integer stock
) {}