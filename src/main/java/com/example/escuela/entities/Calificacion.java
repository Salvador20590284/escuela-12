package com.example.escuela.entities;

import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "CALIFICACIONES")
@NoArgsConstructor
@AllArgsConstructor
@Getter @Builder
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CALIFICACION")
    private Long id;

    @Column(name = "CALIFICACION", nullable = false,
            precision = 3, scale = 1)
    private BigDecimal calificacion;

    @Builder.Default
    @Column(name = "FECHA_REGISTRO", nullable = false, updatable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_INSCRIPCION",
            nullable = false, unique = true, updatable = false)
    private Inscripcion inscripcion;

    public static Calificacion create(Inscripcion inscripcion,
                                      BigDecimal calificacion) {

        if (inscripcion == null) {
            throw new DatoInvalidoException("Inscripción requerida");
        }

        validarDatos(calificacion);

        return Calificacion.builder()
                .inscripcion(inscripcion)
                .calificacion(calificacion)
                .build();
    }

    public void actualizar(BigDecimal calificacion) {

        validarDatos(calificacion);

        this.calificacion = calificacion;
    }

    private static void validarDatos(BigDecimal calificacion) {

        if (calificacion == null) {
            throw new DatoInvalidoException("Calificación requerida");
        }

        ValoresNumericosUtils.validarRangoBigDecimal(
                calificacion, BigDecimal.ZERO, BigDecimal.TEN,
                "La calificación debe encontrarse entre 0 y 10");

        ValoresNumericosUtils.validarDecimales(calificacion, 1,
                "La calificación solo puede contener un decimal");
    }
}