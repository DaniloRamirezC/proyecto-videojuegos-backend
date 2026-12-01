package com.retrogaming.service_contacto.controller;

import com.retrogaming.service_contacto.dto.ContactoRequest;
import com.retrogaming.service_contacto.dto.ContactoResponse;
import com.retrogaming.service_contacto.service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contactos")
@Tag(name = "Contactos", description = "Recepción y administración de mensajes de contacto")
public class ContactoController {

    private final ContactoService service;

    public ContactoController(ContactoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Enviar un mensaje de contacto (público)")
    public ResponseEntity<ContactoResponse> crear(@Valid @RequestBody ContactoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @GetMapping
    @Operation(summary = "Listar mensajes de contacto (requiere JWT)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<ContactoResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un mensaje por ID (requiere JWT)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ContactoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un mensaje (requiere JWT)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ContactoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ContactoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un mensaje (requiere JWT)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
