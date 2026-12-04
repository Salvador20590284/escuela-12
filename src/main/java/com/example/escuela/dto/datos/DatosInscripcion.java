package com.example.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información resumida de una inscripción")
public record DatosInscripcion(

        @Schema(description = "Datos del alumno")
        DatosAlumno alumno,

        @Schema(description = "Datos del grupo")
        DatosGrupoResumen grupo,

        @Schema(description = "Fecha de inscripción", example = "11/02/2026")
        String fechaInscripcion

) {}