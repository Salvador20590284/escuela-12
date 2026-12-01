package com.example.escuela.dto.datos;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de una materia inscrita y su calificación")
public record DatosCalificacion(

        @Schema(description = "Nombre del curso",
                example = "Matemáticas I")
        String curso,

        @Schema(description = "Periodo escolar",
                example = "2025-01")
        String periodo,

        @Schema(description = "Calificación obtenida o null si no existe",
                example = "8.0", nullable = true)
        @JsonInclude(JsonInclude.Include.ALWAYS)
        BigDecimal calificacion

) {}