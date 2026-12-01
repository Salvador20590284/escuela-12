package com.example.escuela.entities;

import com.example.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "ALUMNOS")
@NoArgsConstructor
@Getter
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ALUMNO")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EMAIL", length = 100,
            nullable = false, unique = true)
    private String email;

    @Column(name = "MATRICULA", length = 10,
            nullable = false, unique = true)
    private String matricula;

    @Column(name = "FECHA_INGRESO", updatable = false)
    private LocalDate fechaIngreso;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "alumno")
    private List<Inscripcion> inscripciones = new ArrayList<>();

    public static Alumno create(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String email,
            String matricula) {

        validarDatos(nombre, apellidoPaterno,
                apellidoMaterno, email, matricula);

        Alumno alumno = new Alumno();

        alumno.nombre = nombre;
        alumno.apellidoPaterno = apellidoPaterno;
        alumno.apellidoMaterno = apellidoMaterno;
        alumno.email = email;
        alumno.matricula = matricula;
        alumno.fechaIngreso = LocalDate.now();

        return alumno;
    }

    public void actualizar(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String email,
            String matricula) {

        validarDatos(nombre, apellidoPaterno,
                apellidoMaterno, email, matricula);

        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.email = email;
        this.matricula = matricula;
    }

    public boolean hayCambiosDatosPersonales(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno) {

        return !Objects.equals(this.nombre, nombre)
                || !Objects.equals(this.apellidoPaterno, apellidoPaterno)
                || !Objects.equals(this.apellidoMaterno, apellidoMaterno);
    }

    public BigDecimal calcularPromedio() {

        List<BigDecimal> calificaciones = inscripciones.stream()
                .map(Inscripcion::getCalificacion)
                .filter(Objects::nonNull)
                .map(Calificacion::getCalificacion)
                .filter(Objects::nonNull)
                .toList();

        if (calificaciones.isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }

        BigDecimal suma = calificaciones.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return suma.divide(
                BigDecimal.valueOf(calificaciones.size()),
                2,
                RoundingMode.HALF_UP);
    }

    private static void validarDatos(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String email,
            String matricula) {

        StringCustomUtils.validarTamanio(nombre, 1, 50,
                "El nombre debe contener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoPaterno, 1, 50,
                "El apellido paterno debe contener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoMaterno, 1, 50,
                "El apellido materno debe contener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(email, 1, 100,
                "El email debe contener entre 1 y 100 caracteres");

        StringCustomUtils.validarTamanio(matricula, 10, 10,
                "La matrícula debe contener exactamente 10 caracteres");
    }
}