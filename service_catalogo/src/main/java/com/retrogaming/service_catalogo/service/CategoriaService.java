package com.retrogaming.service_catalogo.service;

import com.retrogaming.service_catalogo.dto.CategoriaDTO;
import com.retrogaming.service_catalogo.entities.Categoria;
import com.retrogaming.service_catalogo.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarTodas() {
        return categoriaRepository.findAll().stream()
                .map(c -> new CategoriaDTO(c.getIdCategoria(), c.getNombreCategoria()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaDTO obtenerPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada con ID: " + id));
        return new CategoriaDTO(categoria.getIdCategoria(), categoria.getNombreCategoria());
    }

    @Transactional
    public CategoriaDTO crear(CategoriaDTO dto) {
        if (categoriaRepository.existsByNombreCategoriaIgnoreCase(dto.nombreCategoria())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ya existe una categoría con ese nombre");
        }
        Categoria nueva = Categoria.builder()
                .nombreCategoria(dto.nombreCategoria())
                .build();
        Categoria guardada = categoriaRepository.save(nueva);
        return new CategoriaDTO(guardada.getIdCategoria(), guardada.getNombreCategoria());
    }

    @Transactional
    public CategoriaDTO actualizar(Long id, CategoriaDTO dto) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada con ID: " + id));
        categoria.setNombreCategoria(dto.nombreCategoria());
        Categoria actualizada = categoriaRepository.save(categoria);
        return new CategoriaDTO(actualizada.getIdCategoria(), actualizada.getNombreCategoria());
    }

    @Transactional
    public void eliminar(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada con ID: " + id);
        }
        categoriaRepository.deleteById(id);
    }
}