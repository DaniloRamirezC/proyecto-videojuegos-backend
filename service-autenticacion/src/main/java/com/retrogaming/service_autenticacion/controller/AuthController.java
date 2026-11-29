package com.retrogaming.service_autenticacion.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.retrogaming.service_autenticacion.dto.AuthRequestDTO;
import com.retrogaming.service_autenticacion.dto.AuthResponseDTO;
import com.retrogaming.service_autenticacion.dto.LoginRequestDTO;
import com.retrogaming.service_autenticacion.entities.Usuario;
import com.retrogaming.service_autenticacion.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/auth")
@Tag(name = "Autenticación y Usuarios", description = "Gestión de usuarios y contraseñas")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar un nuevo usuario")
    public ResponseEntity<AuthResponseDTO> registrar(@Valid @RequestBody AuthRequestDTO request){
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarUsuario(request));
    }
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request){
        return ResponseEntity.ok(authService.iniciarSesion(request));
    }
    @GetMapping("/usuarios")
    @Operation(summary = "Listar todos los usuarios (solo Admin)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<Usuario>> listarUsuarios(){
        return ResponseEntity.ok(authService.listarUsuarios());
    }
    @GetMapping("/usuarios/{id}")
    @Operation(summary = "Obtener usuario por ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Usuario> obtenerUsuario(@PathVariable Long id){
        return ResponseEntity.ok(authService.obtenerPorId(id));
    }
    @DeleteMapping()
    @Operation(summary = "Desactivar usuario por ID (solo Admin)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id){
        authService.desactivarUsuario(id);
        return ResponseEntity.noContent().build();
    }

}
