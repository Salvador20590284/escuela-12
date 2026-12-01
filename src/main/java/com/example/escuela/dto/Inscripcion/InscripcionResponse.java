package com.example.escuela.dto.Inscripcion;

import com.example.escuela.dto.datos.DatosAlumno;
import com.example.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de una inscripción")
public record InscripcionResponse(

        @Schema(description = "ID de la inscripción", example = "1")
        Long id,

        @Schema(
                description = "Datos del alumno inscrito",
                example = """
                        {
                            "nombre": "Pedro",
                            "apellidoPaterno": "López",
                            "apellidoMaterno": "García",
                            "matricula": "2026001234"
                        }
                        """
        )
        DatosAlumno alumno,

        @Schema(
                description = "Datos del grupo",
                example = """
                        {
                            "curso": {
                                "nombre": "Matemáticas I",
                                "descripcion": "Curso de cálculo integral",
                                "creditos": 5
                            },
                            "maestro": {
                                "nombre": "Juan",
                                "apellidoPaterno": "Pérez",
                                "apellidoMaterno": "García"
                            },
                            "aula": {
                                "nombre": "Aula 101",
                                "capacidad": 30
                            },
                            "periodo": "2026-02"
                        }
                        """
        )
        DatosGrupo grupo

) {}