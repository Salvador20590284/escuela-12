package com.example.escuela.entities;

import com.example.escuela.utils.StringCustomUtils;
import com.example.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "AULAS")
@NoArgsConstructor
@AllArgsConstructor
@Getter @Builder
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_AULA")
    private Long id;

    @Column(name = "NOMBRE", length = 30, nullable = false, unique = true)
    private String nombre;

    @Column(name = "CAPACIDAD", nullable = false)
    private Integer capacidad;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "aula")
    @Builder.Default
    private List<Grupo> grupos = new ArrayList<>();

    public static Aula create(String nombre, Integer capacidad) {

        validarDatos(nombre, capacidad);

        return Aula.builder()
                .nombre(nombre)
                .capacidad(capacidad)
                .build();
    }

    public void actualizar(String nombre, Integer capacidad) {

        validarDatos(nombre, capacidad);

        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    private static void validarDatos(String nombre,
                                     Integer capacidad) {

        StringCustomUtils.validarTamanio(nombre, 1, 30,
                "El nombre debe contener entre 1 y 30 caracteres");

        ValoresNumericosUtils.validarRangoEntero(capacidad, 1, 9999,
                "La capacidad debe encontrarse entre 1 y 9999");
    }
}