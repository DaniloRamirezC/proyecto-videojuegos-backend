package com.retrogaming.service_contacto.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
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

import com.retrogaming.service_contacto.dto.ContactoRequest;
import com.retrogaming.service_contacto.dto.ContactoResponse;
import com.retrogaming.service_contacto.entity.Contacto;
import com.retrogaming.service_contacto.repository.ContactoRepository;

@ExtendWith(MockitoExtension.class)
class ContactoServiceTest {
    @Mock 
    private ContactoRepository contactoRepository;

    @InjectMocks 
    private ContactoService contactoService;

    private Contacto contacto;

    @BeforeEach 
    void setUp(){
        contacto = new Contacto("Juan Pérez","juan.perez@correo.cl","Consulta por stock de Super Mario Galaxy");
    }
    @Test 
    void listarTodosContactosMapeados(){
        when(contactoRepository.findAll()).thenReturn(List.of(contacto));
        List<ContactoResponse> resultado = contactoService.listar();
        assertEquals(1, resultado.size());
        assertEquals("juan.perez@correo.cl", resultado.get(0).emailContacto());
    }
    @Test 
    void obtenerCuandoExisteYNoExiste(){
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));
        ContactoResponse encontrado = contactoService.obtener(1L);
        assertEquals("Juan Pérez", encontrado.nombreContacto());

        when(contactoRepository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> contactoService.obtener(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
    @Test 
    void crearNormalizarEspaciosYMinusculasEnEmail(){
        ContactoRequest req = new ContactoRequest(" Juan Pérez  ", " JUAN.PEREZ@CORREO.CL ", " Hola mundo ");
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));
        ContactoResponse creado = contactoService.crear(req);

        assertEquals("Juan Pérez", creado.nombreContacto());
        assertEquals("juan.perez@correo.cl", creado.emailContacto());
        assertEquals("Hola mundo", creado.mensaje());
    }
    @Test 
    void actualizarCuandoExiste(){
        ContactoRequest req = new ContactoRequest("Nuevo Nombre", "NUEVO@CORREO.CL", "Nuevo mensaje");
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactoResponse actualizado = contactoService.actualizar(1L, req);

        assertEquals("Nuevo Nombre", actualizado.nombreContacto());
        assertEquals("nuevo@correo.cl", actualizado.emailContacto());
    }
    @Test 
    void eliminarCuandoExiste(){
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));

        contactoService.eliminar(1L);

        verify(contactoRepository, times(1)).delete(contacto);
    }
}
