package com.retrogaming.service_autenticacion.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.retrogaming.service_autenticacion.dto.AuthRequestDTO;
import com.retrogaming.service_autenticacion.dto.AuthResponseDTO;
import com.retrogaming.service_autenticacion.dto.LoginRequestDTO;
import com.retrogaming.service_autenticacion.entities.Rol;
import com.retrogaming.service_autenticacion.entities.Usuario;
import com.retrogaming.service_autenticacion.repository.RolRepository;
import com.retrogaming.service_autenticacion.repository.UsuarioRepository;
import com.retrogaming.service_autenticacion.security.JwtService;

@Service 
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       RolRepository rolRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService){
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    @Transactional 
    public AuthResponseDTO registrarUsuario(AuthRequestDTO request){
        if(usuarioRepository.existsByEmail(request.getEmail())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya está registrado");
        }

        if(request.getRut() != null && !request.getRut().isBlank()
            && usuarioRepository.existsByRut(request.getRut())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El RUT ya está registrado");
        }

        String nombreRol;
        if (request.getEmail() != null && request.getEmail().trim().toLowerCase().endsWith("@retrogaming.cl")) {
            nombreRol = "ADMIN";
        } else if (request.getRol() != null && !request.getRol().isBlank()) {
            nombreRol = request.getRol().trim().toUpperCase();
        } else {
            nombreRol = "CLIENTE";
        }
        Rol rolAsignado = rolRepository.findByNombre(nombreRol)
            .orElseGet(() -> rolRepository.save(Rol.builder().nombre(nombreRol).build()));

        Usuario usuarioNuevo = Usuario.builder()
                .rut(request.getRut())
                .nombre(request.getNombre())
                .apellidos(request.getApellidos())
                .email(request.getEmail())
                .contrasena(passwordEncoder.encode(request.getContrasena()))
                .fechaNacimiento(request.getFechaNacimiento())
                .calle(request.getCalle())
                .departamento(request.getDepartamento())
                .region(request.getRegion())
                .comuna(request.getComuna())
                .comentarios(request.getComentarios())
                .rol(rolAsignado)
                .build();

        Usuario usuarioGuardado = usuarioRepository.save(usuarioNuevo);
        String token = jwtService.generarToken(usuarioGuardado);
        return AuthResponseDTO.builder()
                .token(token)
                .idUsuario(usuarioGuardado.getIdUsuario())
                .nombre(usuarioGuardado.getNombre())
                .email(usuarioGuardado.getEmail())
                .rol(usuarioGuardado.getRol().getNombre())
                .build();
    }
    @Transactional(readOnly = true)
    public AuthResponseDTO iniciarSesion(LoginRequestDTO request){
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
            .orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        if(!passwordEncoder.matches(request.getContrasena(), usuario.getContrasena())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Correo o contraseña incorrectos");     
        }
        if(Boolean.FALSE.equals(usuario.getActivo())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta de usuario está desactivada");
        }
        String token = jwtService.generarToken(usuario);
        return AuthResponseDTO.builder()
                .token(token)
                .idUsuario(usuario.getIdUsuario())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(usuario.getRol().getNombre())
                .build();
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios(){
        return usuarioRepository.findAll();
    }
    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Long id){
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
    @Transactional 
    public void desactivarUsuario(Long id){
        Usuario usuario = obtenerPorId(id);
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    
}   
