package com.example.escuela.dto.Grupo;

import com.example.escuela.dto.datos.DatosAula;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.dto.datos.DatosMaestro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Información de un grupo")
public record GrupoResponse(

        @Schema(description = "ID del grupo", example = "1")
        Long id,

        @Schema(description = "Datos del curso",
                example = """
                        {
                        "nombre": "Matemáticas I",
                            "descripcion": "Fundamentos matemáticos para nivel básico",
                            "creditos": 6
                        }
                        """)
        DatosCurso curso,

        @Schema(description = "Datos del maestro",
                example = """
                        {
                            "nombre": "Laura Martínez Martínez",
                            "email": "laura.martinez@escuela.com",
                            "telefono": "5551010789"
                        }
                        """)
        DatosMaestro maestro,

        @Schema(description = "Datos del aula",
                example = """
                        {
                            "nombre": "Aula 101",
                            "capacidad": 30
                        }
                        """)
        DatosAula aula,

        @Schema(description = "Horarios del grupo",
                example = """
                        [
                            "Lunes 08:00 - 10:00",
                            "Miércoles 08:00 - 10:00"
                        ]
                        """)
        List<String> horarios,

        @Schema(description = "Periodo del grupo", example = "2026-01")
        String periodo

) {}