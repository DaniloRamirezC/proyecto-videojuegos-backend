package com.retrogaming.service_pedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.retrogaming.service_pedidos.dto.DetallePedidoRequestDTO;
import com.retrogaming.service_pedidos.dto.PedidoRequestDTO;
import com.retrogaming.service_pedidos.dto.PedidoResponseDTO;
import com.retrogaming.service_pedidos.entities.DetallePedido;
import com.retrogaming.service_pedidos.entities.Pedido;
import com.retrogaming.service_pedidos.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {
    
    @Mock
    private PedidoRepository pedidoRepository;
    
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RestClient restClientMock;

    private PedidoService pedidoService;

    private Pedido pedido;
    
    @BeforeEach
    void setUp() {
        pedidoService = new PedidoService(pedidoRepository, "http://localhost:8082");
        ReflectionTestUtils.setField(pedidoService, "restClient", restClientMock);

        pedido = new Pedido();
        pedido.setIdPedido(1L);
        pedido.setUsuarioId(5L);
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setEstado("PENDIENTE");
        pedido.setDireccionEnvio("Av. Pajaritos 1234, Maipú");
        pedido.setSubtotal(30000);
        pedido.setTotal(30000);

        DetallePedido det = new DetallePedido();
        det.setIdDetalle(100L);
        det.setVideojuegoId(10L);
        det.setCantidad(2);
        pedido.addDetalle(det);
    }
    @Test
    void listarPedidosConUsuario() {
        when(pedidoRepository.findByUsuarioId(5L)).thenReturn(List.of(pedido));
        when(pedidoRepository.findAll()).thenReturn(List.of(pedido));

        assertEquals(1, pedidoService.listarPedidos(5L).size());
        assertEquals(1, pedidoService.listarPedidos(null).size());
    }
    @Test
    void obtenerPorIdCuandoExisteYNoExiste() {
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        assertEquals(1L, pedidoService.obtenerPorId(1L).getIdPedido());

        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> pedidoService.obtenerPorId(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
    @Test
    void crearPedidoCuandoHayStock_DebeCalcularTotalYDescontarStock() {
        DetallePedidoRequestDTO detalleReq = new DetallePedidoRequestDTO();
        detalleReq.setVideojuegoId(10L);
        detalleReq.setCantidad(2);

        PedidoRequestDTO request = new PedidoRequestDTO();
        request.setUsuarioId(5L);
        request.setDireccionEnvio("  Av. Pajaritos 1234, Maipú  ");
        request.setDetalles(List.of(detalleReq));

        when(restClientMock.get()
                .uri(eq("/api/videojuegos/{id}"), eq(10L))
                .retrieve()
                .body(Map.class))
                .thenReturn(Map.of("precio", 15000, "stock", 5, "nombreVideojuego", "Super Metroid"));

        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setIdPedido(1L);
            return p;
        });

        PedidoResponseDTO respuesta = pedidoService.crearPedido(request);

        assertEquals("PENDIENTE", respuesta.getEstado());
        assertEquals(30000, respuesta.getSubtotal());
        assertEquals(30000, respuesta.getTotal());
        assertEquals("Av. Pajaritos 1234, Maipú", respuesta.getDireccionEnvio());
    }
    @Test
    void crearPedidoCuandoStockInsuficiente() {
        DetallePedidoRequestDTO detalleReq = new DetallePedidoRequestDTO();
        detalleReq.setVideojuegoId(10L);
        detalleReq.setCantidad(10);

        PedidoRequestDTO request = new PedidoRequestDTO();
        request.setUsuarioId(5L);
        request.setDireccionEnvio("Maipú");
        request.setDetalles(List.of(detalleReq));

        when(restClientMock.get()
                .uri(eq("/api/videojuegos/{id}"), eq(10L))
                .retrieve()
                .body(Map.class))
                .thenReturn(Map.of("precio", 15000, "stock", 2, "nombreVideojuego", "Super Metroid"));

        assertThrows(ResponseStatusException.class, () -> pedidoService.crearPedido(request));
        verify(pedidoRepository, never()).save(any());
    }
    @Test
    void cambiarEstadoFlujoValidoEInvalido() {
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponseDTO pagado = pedidoService.cambiarEstado(1L, "pagado");
        assertEquals("PAGADO", pagado.getEstado());

        // Estado inválido
        ResponseStatusException exInvalido = assertThrows(ResponseStatusException.class,
                () -> pedidoService.cambiarEstado(1L, "PERDIDO"));
        assertEquals(HttpStatus.BAD_REQUEST, exInvalido.getStatusCode());

        // Pedido CANCELADO no puede pasar a ENVIADO
        pedido.setEstado("CANCELADO");
        ResponseStatusException exConflicto = assertThrows(ResponseStatusException.class,
                () -> pedidoService.cambiarEstado(1L, "ENVIADO"));
        assertEquals(HttpStatus.CONFLICT, exConflicto.getStatusCode());
    }
    @Test
    void eliminarPedidoCuandoExisteYNoExiste() {
        when(pedidoRepository.existsById(1L)).thenReturn(true);
        pedidoService.eliminarPedido(1L);
        verify(pedidoRepository).deleteById(1L);

        when(pedidoRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> pedidoService.eliminarPedido(99L));
    }
}
