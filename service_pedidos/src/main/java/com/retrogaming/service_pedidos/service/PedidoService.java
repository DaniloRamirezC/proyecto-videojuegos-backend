package com.retrogaming.service_pedidos.service;

import com.retrogaming.service_pedidos.dto.*;
import com.retrogaming.service_pedidos.entities.DetallePedido;
import com.retrogaming.service_pedidos.entities.Pedido;
import com.retrogaming.service_pedidos.repository.PedidoRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PedidoService {

    private static final Set<String> ESTADOS_VALIDOS = Set.of("PENDIENTE", "PAGADO", "ENVIADO", "CANCELADO");

    private final PedidoRepository pedidoRepository;
    private final RestClient restClient;
    private final String catalogoServiceUrl;

    public PedidoService(PedidoRepository pedidoRepository,
                         @Value("${catalogo.service.url}") String catalogoServiceUrl) {
        this.pedidoRepository = pedidoRepository;
        this.catalogoServiceUrl = catalogoServiceUrl;
        this.restClient = RestClient.builder()
                .baseUrl(catalogoServiceUrl)
                .build();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarPedidos(Long usuarioId) {
        List<Pedido> pedidos = (usuarioId != null)
                ? pedidoRepository.findByUsuarioId(usuarioId)
                : pedidoRepository.findAll();
        return pedidos.stream().map(this::toResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO obtenerPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado con ID: " + id));
        return toResponseDTO(pedido);
    }

    @Transactional
    public PedidoResponseDTO crearPedido(PedidoRequestDTO request) {
        Pedido pedido = new Pedido();
        pedido.setUsuarioId(request.getUsuarioId());
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setDireccionEnvio(request.getDireccionEnvio().trim());

        String estadoInicial = (request.getEstado() == null || request.getEstado().isBlank())
                ? "PENDIENTE"
                : normalizarEstado(request.getEstado());
        pedido.setEstado(estadoInicial);

        int subtotalCalculado = agregarDetallesYCalcularSubtotal(pedido, request.getDetalles());
        pedido.setSubtotal(subtotalCalculado);
        pedido.setTotal(subtotalCalculado);

        Pedido guardado = pedidoRepository.save(pedido);

        for (DetallePedidoRequestDTO item : request.getDetalles()) {
            descontarStockVideojuego(item.getVideojuegoId(), item.getCantidad());
        }

        return toResponseDTO(guardado);
    }

    @Transactional
    public PedidoResponseDTO actualizarPedido(Long id, PedidoRequestDTO request) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado con ID: " + id));

        pedido.setUsuarioId(request.getUsuarioId());
        pedido.setDireccionEnvio(request.getDireccionEnvio().trim());

        if (request.getEstado() != null && !request.getEstado().isBlank()) {
            pedido.setEstado(normalizarEstado(request.getEstado()));
        }

        pedido.clearDetalles();
        int subtotalCalculado = agregarDetallesYCalcularSubtotal(pedido, request.getDetalles());
        pedido.setSubtotal(subtotalCalculado);
        pedido.setTotal(subtotalCalculado);

        Pedido actualizado = pedidoRepository.save(pedido);
        return toResponseDTO(actualizado);
    }

    @Transactional
    public PedidoResponseDTO cambiarEstado(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado con ID: " + id));

        String estadoNormalizado = normalizarEstado(nuevoEstado);
        if ("CANCELADO".equals(pedido.getEstado()) && "ENVIADO".equals(estadoNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede marcar como ENVIADO un pedido CANCELADO");
        }

        pedido.setEstado(estadoNormalizado);
        return toResponseDTO(pedidoRepository.save(pedido));
    }

    @Transactional
    public void eliminarPedido(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado con ID: " + id);
        }
        pedidoRepository.deleteById(id);
    }

    private int agregarDetallesYCalcularSubtotal(Pedido pedido, List<DetallePedidoRequestDTO> detallesDTO) {
        int subtotal = 0;
        for (DetallePedidoRequestDTO item : detallesDTO) {
            int precioUnitario = obtenerPrecioVideojuego(item.getVideojuegoId(), item.getCantidad());
            subtotal += precioUnitario * item.getCantidad();

            DetallePedido detalle = new DetallePedido();
            detalle.setVideojuegoId(item.getVideojuegoId());
            detalle.setCantidad(item.getCantidad());
            pedido.addDetalle(detalle);
        }
        return subtotal;
    }

    @SuppressWarnings("unchecked")
    private int obtenerPrecioVideojuego(Long videojuegoId, int cantidad) {
        try {
            Map<String, Object> response = restClient.get()
                    .uri("/api/videojuegos/{id}", videojuegoId)
                    .retrieve()
                    .body(Map.class);

           if (response == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Videojuego no encontrado con ID: " + videojuegoId
                );
            }
            int stockDisponible = (response.get("stock") instanceof Number s) ? s.intValue() : 0;
            if (stockDisponible < cantidad) {
                String nombre = String.valueOf(response.getOrDefault("nombreVideojuego", "ID " + videojuegoId));
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Stock insuficiente para " + nombre + " (disponible: " + stockDisponible + ")"
                );
            }

            if (response.get("precio") instanceof Number num) {
                return num.intValue();
            }
            return 0;
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Videojuego no encontrado con ID: " + videojuegoId + " en " + catalogoServiceUrl
                );
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Error al consultar el videojuego " + videojuegoId + " en servicio-catalogo"
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo consultar el videojuego " + videojuegoId + " en servicio-catalogo"
            );
        }
    }

    private void descontarStockVideojuego(Long videojuegoId, int cantidad) {
        String authHeader = obtenerAuthorizationHeader();
        try {
            var requestSpec = restClient.patch()
                    .uri("/api/videojuegos/{id}/descontar-stock?cantidad={cantidad}", videojuegoId, cantidad);

            if (authHeader != null && !authHeader.isBlank()) {
                requestSpec = requestSpec.header("Authorization", authHeader);
            }

            requestSpec.retrieve().toBodilessEntity();
        } catch (RestClientResponseException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo descontar el stock del videojuego " + videojuegoId + " (" + ex.getStatusCode().value() + ")"
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Error de conexión al descontar stock en servicio-catalogo"
            );
        }
    }

    private String obtenerAuthorizationHeader() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest currentRequest = attrs.getRequest();
            return currentRequest.getHeader("Authorization");
        }
        return null;
    }

    private String normalizarEstado(String estado) {
        String upper = estado.trim().toUpperCase();
        if (!ESTADOS_VALIDOS.contains(upper)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido: " + estado + ". Estados permitidos: " + ESTADOS_VALIDOS
            );
        }
        return upper;
    }

    private PedidoResponseDTO toResponseDTO(Pedido pedido) {
        PedidoResponseDTO dto = new PedidoResponseDTO();
        dto.setIdPedido(pedido.getIdPedido());
        dto.setUsuarioId(pedido.getUsuarioId());
        dto.setFechaPedido(pedido.getFechaPedido());
        dto.setEstado(pedido.getEstado());
        dto.setSubtotal(pedido.getSubtotal());
        dto.setTotal(pedido.getTotal());
        dto.setDireccionEnvio(pedido.getDireccionEnvio());

        List<DetallePedidoResponseDTO> detallesDTO = pedido.getDetalles().stream().map(d -> {
            DetallePedidoResponseDTO dDto = new DetallePedidoResponseDTO();
            dDto.setIdDetalle(d.getIdDetalle());
            dDto.setVideojuegoId(d.getVideojuegoId());
            dDto.setCantidad(d.getCantidad());
            return dDto;
        }).toList();

        dto.setDetalles(detallesDTO);
        return dto;
    }
}