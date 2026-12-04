package com.retrogaming.service_autenticacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.retrogaming.service_autenticacion.dto.AuthRequestDTO;
import com.retrogaming.service_autenticacion.dto.AuthResponseDTO;
import com.retrogaming.service_autenticacion.dto.LoginRequestDTO;
import com.retrogaming.service_autenticacion.entities.Rol;
import com.retrogaming.service_autenticacion.entities.Usuario;
import com.retrogaming.service_autenticacion.repository.RolRepository;
import com.retrogaming.service_autenticacion.repository.UsuarioRepository;
import com.retrogaming.service_autenticacion.security.JwtService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    
    @Mock 
    private UsuarioRepository usuarioRepository;

    @Mock 
    private RolRepository rolRepository;

    @Mock 
    private PasswordEncoder passwordEncoder;

    @Mock 
    private JwtService jwtService;

    @InjectMocks 
    private AuthService authService;

    private Rol rolCliente;
    private Rol rolAdmin;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        rolCliente = Rol.builder().idRol(1L).nombre("CLIENTE").build();
        rolAdmin = Rol.builder().idRol(2L).nombre("ADMIN").build();

        usuario = Usuario.builder()
                .idUsuario(1L)
                .rut("12345678-9")
                .nombre("Juan")
                .apellidos("Pérez")
                .email("juan.perez@correo.cl")
                .contrasena("$2a$10$hashedPassword")
                .activo(true)
                .rol(rolCliente)
                .build();
    }
    @Test
    void registrarUsuarioComoClienteNuevo_RetornarToken() {
        AuthRequestDTO req = new AuthRequestDTO();
        req.setRut("12345678-9");
        req.setNombre("Juan");
        req.setApellidos("Pérez");
        req.setEmail("juan.perez@correo.cl");
        req.setContrasena("secreto123");
        req.setFechaNacimiento(LocalDate.of(1995, 2, 10));
        req.setCalle("Av. Pajaritos 100");
        req.setRegion("Metropolitana");
        req.setComuna("Maipú");

        when(usuarioRepository.existsByEmail("juan.perez@correo.cl")).thenReturn(false);
        when(usuarioRepository.existsByRut("12345678-9")).thenReturn(false);
        when(rolRepository.findByNombre("CLIENTE")).thenReturn(Optional.of(rolCliente));
        when(passwordEncoder.encode("secreto123")).thenReturn("$2a$10$hashedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(jwtService.generarToken(usuario)).thenReturn("jwt-token-cliente");

        AuthResponseDTO respuesta = authService.registrarUsuario(req);

        assertEquals("jwt-token-cliente", respuesta.getToken());
        assertEquals("CLIENTE", respuesta.getRol());
        assertEquals("juan.perez@correo.cl", respuesta.getEmail());
        verify(usuarioRepository).save(any(Usuario.class));
    }
    @Test
    void registrarUsuario_ConCorreoRetrogaming() {
        AuthRequestDTO req = new AuthRequestDTO();
        req.setNombre("Admin");
        req.setApellidos("Retro");
        req.setEmail("admin@retrogaming.cl");
        req.setContrasena("admin123");

        Usuario adminGuardado = Usuario.builder()
                .idUsuario(2L)
                .nombre("Admin")
                .email("admin@retrogaming.cl")
                .rol(rolAdmin)
                .build();

        when(usuarioRepository.existsByEmail("admin@retrogaming.cl")).thenReturn(false);
        when(rolRepository.findByNombre("ADMIN")).thenReturn(Optional.empty());
        when(rolRepository.save(any(Rol.class))).thenReturn(rolAdmin);
        when(passwordEncoder.encode("admin123")).thenReturn("$2a$10$adminHash");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(adminGuardado);
        when(jwtService.generarToken(adminGuardado)).thenReturn("jwt-token-admin");

        AuthResponseDTO respuesta = authService.registrarUsuario(req);

        assertEquals("ADMIN", respuesta.getRol());
        assertEquals("jwt-token-admin", respuesta.getToken());
        verify(rolRepository).save(any(Rol.class));
    }
    @Test
    void registrarUsuario_CuandoEmailORutDuplicado() {
        AuthRequestDTO req = new AuthRequestDTO();
        req.setEmail("juan.perez@correo.cl");
        req.setRut("12345678-9");

        // Email duplicado
        when(usuarioRepository.existsByEmail("juan.perez@correo.cl")).thenReturn(true);
        ResponseStatusException exEmail = assertThrows(ResponseStatusException.class,
                () -> authService.registrarUsuario(req));
        assertEquals(HttpStatus.BAD_REQUEST, exEmail.getStatusCode());

        // RUT duplicado
        when(usuarioRepository.existsByEmail("juan.perez@correo.cl")).thenReturn(false);
        when(usuarioRepository.existsByRut("12345678-9")).thenReturn(true);
        ResponseStatusException exRut = assertThrows(ResponseStatusException.class,
                () -> authService.registrarUsuario(req));
        assertEquals(HttpStatus.BAD_REQUEST, exRut.getStatusCode());
        verify(usuarioRepository, never()).save(any());
    }
    @Test
    void iniciarSesion_CuandoCredencialesValidas() {
        LoginRequestDTO login = new LoginRequestDTO();
        login.setEmail("juan.perez@correo.cl");
        login.setContrasena("secreto123");

        when(usuarioRepository.findByEmail("juan.perez@correo.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("secreto123", "$2a$10$hashedPassword")).thenReturn(true);
        when(jwtService.generarToken(usuario)).thenReturn("jwt-login-ok");

        AuthResponseDTO respuesta = authService.iniciarSesion(login);

        assertEquals("jwt-login-ok", respuesta.getToken());
        assertEquals(1L, respuesta.getIdUsuario());
    }

    @Test
    void iniciarSesion_CuandoPasswordIncorrectaOCuentaInactiva() {
        LoginRequestDTO login = new LoginRequestDTO();
        login.setEmail("juan.perez@correo.cl");
        login.setContrasena("claveMala");

        // Contraseña incorrecta -> 401
        when(usuarioRepository.findByEmail("juan.perez@correo.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("claveMala", "$2a$10$hashedPassword")).thenReturn(false);

        ResponseStatusException ex401 = assertThrows(ResponseStatusException.class,
                () -> authService.iniciarSesion(login));
        assertEquals(HttpStatus.UNAUTHORIZED, ex401.getStatusCode());

        // Cuenta desactivada -> 403
        usuario.setActivo(false);
        when(passwordEncoder.matches("claveMala", "$2a$10$hashedPassword")).thenReturn(true);

        ResponseStatusException ex403 = assertThrows(ResponseStatusException.class,
                () -> authService.iniciarSesion(login));
        assertEquals(HttpStatus.FORBIDDEN, ex403.getStatusCode());
    }

    @Test
    void listarObtenerYDesactivarUsuario() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario));
        assertEquals(1, authService.listarUsuarios().size());

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        authService.desactivarUsuario(1L);
        assertFalse(usuario.getActivo());
        verify(usuarioRepository).save(usuario);

        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException ex404 = assertThrows(ResponseStatusException.class,
                () -> authService.obtenerPorId(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex404.getStatusCode());
    }
}
