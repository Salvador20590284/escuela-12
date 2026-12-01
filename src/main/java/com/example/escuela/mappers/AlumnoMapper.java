package com.example.escuela.mappers;

import com.example.escuela.dto.Alumno.AlumnoRequest;
import com.example.escuela.dto.Alumno.AlumnoResponse;
import com.example.escuela.dto.datos.DatosCalificacion;
import com.example.escuela.entities.Alumno;
import com.example.escuela.utils.StringCustomUtils;
import org.springframework.stereotype.Component;

@Component
public class AlumnoMapper implements
        ResponseMapper<AlumnoResponse, Alumno> {

    public Alumno requestAEntidad(
            AlumnoRequest request,
            String email,
            String matricula) {

        return request == null
                ? null
                : Alumno.create(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                email,
                matricula);
    }

    @Override
    public AlumnoResponse entidadAResponse(Alumno alumno) {

        return alumno == null
                ? null
                : new AlumnoResponse(
                alumno.getId(),

                alumno.getNombre() + " " +
                        alumno.getApellidoPaterno() + " " +
                        alumno.getApellidoMaterno(),

                alumno.getEmail(),
                alumno.getMatricula(),

                StringCustomUtils.localDateAString(
                        alumno.getFechaIngreso()),

                alumno.getInscripciones().stream()
                        .map(inscripcion -> new DatosCalificacion(
                                inscripcion.getGrupo()
                                        .getCurso().getNombre(),

                                inscripcion.getGrupo().getPeriodo(),

                                inscripcion.getCalificacion() == null
                                        ? null
                                        : inscripcion.getCalificacion()
                                        .getCalificacion()))
                        .toList(),

                alumno.calcularPromedio());
    }
}