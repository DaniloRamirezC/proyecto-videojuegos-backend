package com.retrogaming.service_catalogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.retrogaming.service_catalogo.dto.CategoriaDTO;
import com.retrogaming.service_catalogo.entities.Categoria;
import com.retrogaming.service_catalogo.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {
    @Mock 
    private CategoriaRepository categoriaRepository;

    @InjectMocks 
    private CategoriaService categoriaService;

    private Categoria categoria;

    @BeforeEach 
    void setUp(){
        categoria = Categoria.builder()
                .idCategoria(1L)
                .nombreCategoria("Aventura")
                .build();
    }
    @Test 
    void listarTodasCategorias(){
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));

        List<CategoriaDTO> lista = categoriaService.listarTodas();
        assertEquals(1, lista.size());
        assertEquals("Aventura", lista.get(0).nombreCategoria());
    }
    @Test 
    void obtenerPorIdCuandoExisteYNoExiste(){
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        assertEquals("Aventura", categoriaService.obtenerPorId(1L).nombreCategoria());

        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> categoriaService.obtenerPorId(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
    @Test
    void crearCuandoEsNuevaYCuandoEsDuplicada() {
        CategoriaDTO dto = new CategoriaDTO(null, "Arcade");
        when(categoriaRepository.existsByNombreCategoriaIgnoreCase("Arcade")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(
                Categoria.builder().idCategoria(2L).nombreCategoria("Arcade").build()
        );

        CategoriaDTO creada = categoriaService.crear(dto);
        assertEquals(2L, creada.idCategoria());

        when(categoriaRepository.existsByNombreCategoriaIgnoreCase("Arcade")).thenReturn(true);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> categoriaService.crear(dto));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
    @Test
    void actualizarCuandoExiste() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoriaDTO actualizada = categoriaService.actualizar(1L, new CategoriaDTO(1L, "Acción"));

        assertEquals("Acción", actualizada.nombreCategoria());
    }
    @Test
    void eliminarCuandoExisteYNoExiste() {
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        categoriaService.eliminar(1L);
        verify(categoriaRepository).deleteById(1L);

        when(categoriaRepository.existsById(50L)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> categoriaService.eliminar(50L));
    }
}
