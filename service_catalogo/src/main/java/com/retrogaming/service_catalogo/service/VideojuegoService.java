package com.retrogaming.service_catalogo.service;

import com.retrogaming.service_catalogo.dto.VideojuegoRequestDTO;
import com.retrogaming.service_catalogo.dto.VideojuegoResponseDTO;
import com.retrogaming.service_catalogo.entities.Categoria;
import com.retrogaming.service_catalogo.entities.Videojuego;
import com.retrogaming.service_catalogo.repository.CategoriaRepository;
import com.retrogaming.service_catalogo.repository.VideojuegoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideojuegoService {

    private final VideojuegoRepository videojuegoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> listarTodos() {
        return videojuegoRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public VideojuegoResponseDTO obtenerPorId(Long id) {
        Videojuego videojuego = videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado con ID: " + id));
        return toResponseDTO(videojuego);
    }

    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> listarPorCategoria(Long idCategoria) {
        return videojuegoRepository.findByCategoriaIdCategoria(idCategoria).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public VideojuegoResponseDTO crear(VideojuegoRequestDTO dto) {
        Categoria categoria = categoriaRepository.findById(dto.idCategoria())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada con ID: " + dto.idCategoria()));

        Videojuego nuevo = Videojuego.builder()
                .nombreVideojuego(dto.nombreVideojuego())
                .categoria(categoria)
                .precio(dto.precio())
                .stock(dto.stock())
                .build();

        return toResponseDTO(videojuegoRepository.save(nuevo));
    }

    @Transactional
    public VideojuegoResponseDTO actualizar(Long id, VideojuegoRequestDTO dto) {
        Videojuego videojuego = videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado con ID: " + id));

        Categoria categoria = categoriaRepository.findById(dto.idCategoria())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada con ID: " + dto.idCategoria()));

        videojuego.setNombreVideojuego(dto.nombreVideojuego());
        videojuego.setCategoria(categoria);
        videojuego.setPrecio(dto.precio());
        videojuego.setStock(dto.stock());

        return toResponseDTO(videojuegoRepository.save(videojuego));
    }

    @Transactional
    public VideojuegoResponseDTO descontarStock(Long id, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad a descontar debe ser mayor a 0");
        }
        Videojuego videojuego = videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado con ID: " + id));

        if (videojuego.getStock() < cantidad) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock insuficiente para el videojuego: " + videojuego.getNombreVideojuego());
        }

        videojuego.setStock(videojuego.getStock() - cantidad);
        return toResponseDTO(videojuegoRepository.save(videojuego));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!videojuegoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado con ID: " + id);
        }
        videojuegoRepository.deleteById(id);
    }

    private VideojuegoResponseDTO toResponseDTO(Videojuego v) {
        return new VideojuegoResponseDTO(
                v.getIdVideojuego(),
                v.getNombreVideojuego(),
                v.getCategoria().getIdCategoria(),
                v.getCategoria().getNombreCategoria(),
                v.getPrecio(),
                v.getStock()
        );
    }
}