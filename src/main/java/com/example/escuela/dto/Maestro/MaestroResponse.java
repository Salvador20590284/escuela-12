package com.example.escuela.dto.Maestro;

import com.example.escuela.dto.datos.DatosCurso;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Información de un maestro")
public record MaestroResponse(

        @Schema(description = "ID del maestro", example = "1")
        Long id,

        @Schema(description = "Nombre completo del maestro",
                example = "Laura Martínez Martínez")
        String nombre,

        @Schema(description = "Correo electrónico del maestro",
                example = "juan.perez@gmail.com")
        String email,

        @Schema(description = "Teléfono del maestro", example = "4421234567")
        String telefono,

        @Schema(
                description = "Datos de los cursos del maestro",
                example = """
                        [
                            {
                                "nombre": "Matemáticas I",
                                "descripcion": "Curso de cálculo integral",
                                "creditos": 5
                            },
                            {
                                "nombre": "Programación",
                                "descripcion": "Fundamentos de Java",
                                "creditos": 4
                            }
                        ]
                        """
        )
        List<DatosCurso> cursos

) {}