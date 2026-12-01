package com.retrogaming.service_contacto.service;

import com.retrogaming.service_contacto.dto.ContactoRequest;
import com.retrogaming.service_contacto.dto.ContactoResponse;
import com.retrogaming.service_contacto.entity.Contacto;
import com.retrogaming.service_contacto.repository.ContactoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ContactoService {

    private final ContactoRepository repository;

    public ContactoService(ContactoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ContactoResponse> listar() {
        return repository.findAll().stream().map(ContactoResponse::desdeEntidad).toList();
    }

    @Transactional(readOnly = true)
    public ContactoResponse obtener(Long id) {
        return ContactoResponse.desdeEntidad(buscarPorId(id));
    }

    @Transactional
    public ContactoResponse crear(ContactoRequest request) {
        Contacto contacto = new Contacto(
                request.nombreContacto().trim(),
                request.emailContacto().trim().toLowerCase(),
                request.mensaje().trim()
        );
        return ContactoResponse.desdeEntidad(repository.save(contacto));
    }

    @Transactional
    public ContactoResponse actualizar(Long id, ContactoRequest request) {
        Contacto contacto = buscarPorId(id);
        contacto.setNombreContacto(request.nombreContacto().trim());
        contacto.setEmailContacto(request.emailContacto().trim().toLowerCase());
        contacto.setMensaje(request.mensaje().trim());
        return ContactoResponse.desdeEntidad(repository.save(contacto));
    }

    @Transactional
    public void eliminar(Long id) {
        Contacto contacto = buscarPorId(id);
        repository.delete(contacto);
    }

    private Contacto buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un contacto con ID " + id));
    }
}
