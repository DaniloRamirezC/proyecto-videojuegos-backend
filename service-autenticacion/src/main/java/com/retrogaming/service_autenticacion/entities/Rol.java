package com.retrogaming.service_autenticacion.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity 
@Table(name = "rol")
@Getter 
@Setter 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
@ToString 
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Rol {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "id_rol")
    private Long idRol;

    @Column(nullable = false, unique = true, length = 30)
    private String nombre; // Admin, Cliente

}
