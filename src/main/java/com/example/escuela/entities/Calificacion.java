package com.example.escuela.entities;

import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "CALIFICACIONES")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CALIFICACION")
    private Long id;

    @Column(name = "CALIFICACION")
    private BigDecimal calificacion;

    @Builder.Default
    @Column(name = "FECHA_REGISTRO", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_INSCRIPCION", nullable = false, unique = true)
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
                .fechaRegistro(LocalDate.now())
                .build();
    }

    public void actualizar(BigDecimal calificacion) {

        validarDatos(calificacion);

        this.calificacion = calificacion;
    }

    private static void validarDatos(BigDecimal calificacion) {

        ValoresNumericosUtils.validarRangoBigDecimal(
                calificacion, BigDecimal.ZERO, BigDecimal.TEN,
                "La calificación debe encontrarse entre 0 y 10");

        ValoresNumericosUtils.validarDecimales(calificacion, 1,
                "La calificación solo puede contener un decimal");
    }
}