package com.example.escuela.dto.Calificacion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Datos necesarios para registrar o actualizar una calificación")
public record CalificacionRequest(

        @Schema(description = "ID de la inscripción", example = "15")
        @NotNull(message = "El ID de la inscripción es requerido")
        @Positive(message = "El ID de la inscripción debe ser positivo")
        Long idInscripcion,

        @Schema(description = "Calificación del alumno entre 0 y 10, con máximo un decimal",
                example = "8.5")
        @NotNull(message = "La calificación es requerida")
        @DecimalMin(value = "0", message = "La calificación mínima es 0")
        @DecimalMax(value = "10", message = "La calificación máxima es 10")
        @Digits(integer = 2, fraction = 1,
                message = "La calificación solo puede contener un decimal")
        BigDecimal calificacion

) {}