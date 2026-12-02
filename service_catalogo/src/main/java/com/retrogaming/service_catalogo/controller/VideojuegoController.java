package com.retrogaming.service_catalogo.controller;

import com.retrogaming.service_catalogo.dto.VideojuegoRequestDTO;
import com.retrogaming.service_catalogo.dto.VideojuegoResponseDTO;
import com.retrogaming.service_catalogo.service.VideojuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videojuegos")
@RequiredArgsConstructor
@Tag(name = "Videojuegos", description = "Endpoints para la gestión del catálogo de videojuegos")
public class VideojuegoController {

    private final VideojuegoService videojuegoService;

    @GetMapping
    @Operation(summary = "Listar todos los videojuegos")
    public ResponseEntity<List<VideojuegoResponseDTO>> listar() {
        return ResponseEntity.ok(videojuegoService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener videojuego por ID")
    public ResponseEntity<VideojuegoResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(videojuegoService.obtenerPorId(id));
    }

    @GetMapping("/categoria/{idCategoria}")
    @Operation(summary = "Listar videojuegos por categoría")
    public ResponseEntity<List<VideojuegoResponseDTO>> listarPorCategoria(@PathVariable Long idCategoria) {
        return ResponseEntity.ok(videojuegoService.listarPorCategoria(idCategoria));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un nuevo videojuego")
    public ResponseEntity<VideojuegoResponseDTO> crear(@Valid @RequestBody VideojuegoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(videojuegoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un videojuego")
    public ResponseEntity<VideojuegoResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody VideojuegoRequestDTO dto) {
        return ResponseEntity.ok(videojuegoService.actualizar(id, dto));
    }

    @PatchMapping("/{id}/descontar-stock")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Descontar stock de un videojuego")
    public ResponseEntity<VideojuegoResponseDTO> descontarStock(@PathVariable Long id, @RequestParam Integer cantidad) {
        return ResponseEntity.ok(videojuegoService.descontarStock(id, cantidad));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un videojuego")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        videojuegoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}