package com.example.escuela.dto.Grupo;

import com.example.escuela.dto.datos.DatosAula;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.dto.datos.DatosHorario;
import com.example.escuela.dto.datos.DatosMaestro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Información de un grupo")
public record GrupoResponse(

        @Schema(description = "ID del grupo", example = "1")
        Long id,

        @Schema(
                description = "Datos del curso",
                example = """
                        {
                            "nombre": "Matemáticas I",
                            "descripcion": "Curso de cálculo integral",
                            "creditos": 5
                        }
                        """
        )
        DatosCurso curso,

        @Schema(
                description = "Datos del maestro",
                example = """
                        {
                            "nombre": "Juan",
                            "apellidoPaterno": "Pérez",
                            "apellidoMaterno": "García"
                        }
                        """
        )
        DatosMaestro maestro,

        @Schema(
                description = "Datos del aula",
                example = """
                        {
                            "nombre": "Aula 101",
                            "capacidad": 30
                        }
                        """
        )
        DatosAula aula,

        @Schema(description = "Periodo del grupo", example = "2026-02")
        String periodo,

        @Schema(
                description = "Horarios del grupo",
                example = """
                        [
                            {
                                "dia": "LUNES",
                                "horaInicio": "08:00",
                                "horaFin": "10:00"
                            }
                        ]
                        """
        )
        List<DatosHorario> horarios

) {}