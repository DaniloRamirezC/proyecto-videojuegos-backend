package com.retrogaming.service_contacto.repository;

import com.retrogaming.service_contacto.entity.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {
}
