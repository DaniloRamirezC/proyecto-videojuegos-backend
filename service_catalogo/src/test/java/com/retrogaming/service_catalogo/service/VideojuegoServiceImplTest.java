package com.retrogaming.service_catalogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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

import com.retrogaming.service_catalogo.dto.VideojuegoRequestDTO;
import com.retrogaming.service_catalogo.dto.VideojuegoResponseDTO;
import com.retrogaming.service_catalogo.entities.Categoria;
import com.retrogaming.service_catalogo.entities.Videojuego;
import com.retrogaming.service_catalogo.repository.CategoriaRepository;
import com.retrogaming.service_catalogo.repository.VideojuegoRepository;

@ExtendWith(MockitoExtension.class)
class VideojuegoServiceImplTest {
    
    @Mock 
    private VideojuegoRepository videojuegoRepository;

    @Mock 
    private CategoriaRepository categoriaRepository;

    @InjectMocks 
    private VideojuegoService videojuegoService;

    private Categoria categoria;
    private Videojuego videojuego;

    @BeforeEach 
    void setUp(){
        categoria = Categoria.builder()
                    .idCategoria(1L)
                    .nombreCategoria("Simulación")
                    .build();
        videojuego = Videojuego.builder()
                    .idVideojuego(10L)
                    .nombreVideojuego("The Sims 4")
                    .categoria(categoria)
                    .precio(18990)
                    .stock(10)
                    .build();
    }
    @Test 
    void listarTodosLosVideojuegos(){
        when(videojuegoRepository.findAll()).thenReturn(List.of(videojuego));
        List<VideojuegoResponseDTO> resultado = videojuegoService.listarTodos();
        assertEquals(1, resultado.size());
        assertEquals("The Sims 4", resultado.get(0).nombreVideojuego());
        assertEquals("Simulación", resultado.get(0).nombreCategoria());
    }
    @Test 
    void obtenerPorIdCuandoExiste(){
        when(videojuegoRepository.findById(10L)).thenReturn(Optional.of(videojuego));
        VideojuegoResponseDTO resultado = videojuegoService.obtenerPorId(10L);

        assertEquals(10L, resultado.idVideojuego());
        assertEquals(18990, resultado.precio());
    }
    @Test 
    void obtenerPorIdCuandoNoExiste(){
        when(videojuegoRepository.findById(60L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, 
            () -> videojuegoService.obtenerPorId(60L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
    @Test 
    void listarPorCategoriaRetornaFiltrados(){
        when(videojuegoRepository.findByCategoriaIdCategoria(1L)).thenReturn(List.of(videojuego));

        List<VideojuegoResponseDTO> resultado = videojuegoService.listarPorCategoria(1L);
        assertEquals(1, resultado.size());
        verify(videojuegoRepository).findByCategoriaIdCategoria(1L);
    }
    @Test 
    void crearCuandoCategoriaExiste(){
        VideojuegoRequestDTO req = new VideojuegoRequestDTO("Super Mario Galaxy", 1L, 30000,8);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(videojuegoRepository.save(any(Videojuego.class))).thenAnswer(inv -> {
            Videojuego v = inv.getArgument(0);
            v.setIdVideojuego(20L);
            return v;
        });

        VideojuegoResponseDTO creado = videojuegoService.crear(req);
        assertEquals("Super Mario Galaxy", creado.nombreVideojuego());
        assertEquals(8, creado.stock());
    }
    @Test 
    void crearCuandoCategoriaNoExiste4() {
        VideojuegoRequestDTO req = new VideojuegoRequestDTO("Super Mario Galaxy", 99L, 30000, 3);
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> videojuegoService.crear(req));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(videojuegoRepository, never()).save(any());
    }
    @Test 
    void actualizarCuandoExiste(){
        VideojuegoRequestDTO req = new VideojuegoRequestDTO("Just Dance 4", 1L, 20900, 15);
        when(videojuegoRepository.findById(10L)).thenReturn(Optional.of(videojuego));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(videojuegoRepository.save(any(Videojuego.class))).thenAnswer(inv -> inv.getArgument(0));

        VideojuegoResponseDTO actualizado = videojuegoService.actualizar(10L, req);

        assertEquals("Just Dance 4", actualizado.nombreVideojuego());
        assertEquals(20900, actualizado.precio());
        assertEquals(15, actualizado.stock());
    }
    @Test 
    void descontarStock_CuandoHaySuficienteStock(){
        when(videojuegoRepository.findById(10L)).thenReturn(Optional.of(videojuego));
        when(videojuegoRepository.save(any(Videojuego.class))).then(inv -> inv.getArgument(0));

        VideojuegoResponseDTO resultado = videojuegoService.descontarStock(10L, 2);
        assertEquals(8, resultado.stock());
    }
    @Test 
    void descontarStock_CuandoHayCantidadInvalidaOInsuficiente(){
        ResponseStatusException exCero = assertThrows(ResponseStatusException.class,
            () -> videojuegoService.descontarStock(10L, 0));
        assertEquals(HttpStatus.BAD_REQUEST, exCero.getStatusCode());

        when(videojuegoRepository.findById(10L)).thenReturn(Optional.of(videojuego));
        ResponseStatusException exSinStock = assertThrows(ResponseStatusException.class,
            ()-> videojuegoService.descontarStock(10L, 12));
        assertEquals(HttpStatus.BAD_REQUEST, exSinStock.getStatusCode());
    }
    @Test 
    void eliminarCuandoExisteYNoExiste(){
        when(videojuegoRepository.existsById(10L)).thenReturn(true);
        videojuegoService.eliminar(10L);
        verify(videojuegoRepository).deleteById(10L);

        when(videojuegoRepository.existsById(99L)).thenReturn(false);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, ()-> videojuegoService.eliminar(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
