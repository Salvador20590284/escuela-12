
package com.example.escuela.entities;

import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.utils.StringCustomUtils;
import com.example.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CURSOS")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CURSO")
    private Long id;

    @Column(name = "NOMBRE", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    @Column(name = "CREDITOS", nullable = false)
    private Integer creditos;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "curso")
    @Builder.Default
    private List<Grupo> grupos = new ArrayList<>();

    public static Curso create(String nombre, String descripcion,
                               Integer creditos) {

        validarDatos(nombre, descripcion, creditos);

        return Curso.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .creditos(creditos)
                .build();
    }

    public void actualizar(String nombre, String descripcion,
                           Integer creditos) {

        validarDatos(nombre, descripcion, creditos);

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.creditos = creditos;
    }

    private static void validarDatos(String nombre, String descripcion,
                                     Integer creditos) {

        StringCustomUtils.validarTamanio(nombre, 3, 100,
                "El nombre debe contener entre 3 y 100 caracteres");

        if (descripcion != null && descripcion.length() > 200) {
            throw new DatoInvalidoException(
                    "La descripción no puede superar los 200 caracteres");
        }

        ValoresNumericosUtils.validarRangoEntero(creditos, 1, 99,
                "Los créditos deben encontrarse entre 1 y 99");
    }
}
