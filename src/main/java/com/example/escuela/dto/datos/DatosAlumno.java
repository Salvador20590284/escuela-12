package com.example.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un alumno")
public record DatosAlumno(

        @Schema(description = "Nombre completo del alumno",
                example = "Juan Pérez López")
        String nombre,

        @Schema(description = "Matrícula del alumno", example = "A2025001")
        String matricula,

        @Schema(description = "Correo electrónico del alumno",
                example = "juan.perez@alumnos.com")
        String email,

        @Schema(description = "Fecha de ingreso del alumno",
                example = "10/01/2025")
        String fechaIngreso

) {}