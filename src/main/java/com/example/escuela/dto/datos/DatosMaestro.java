package com.example.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un maestro")
public record DatosMaestro(

        @Schema(description = "Nombre del maestro", example = "Juan")
        String nombre,

        @Schema(description = "Apellido paterno del maestro", example = "Pérez")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del maestro", example = "García")
        String apellidoMaterno

) {}