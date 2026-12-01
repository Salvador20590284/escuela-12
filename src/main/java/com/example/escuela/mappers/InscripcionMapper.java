package com.example.escuela.mappers;

import com.example.escuela.dto.Inscripcion.InscripcionRequest;
import com.example.escuela.dto.Inscripcion.InscripcionResponse;
import com.example.escuela.dto.datos.DatosAlumno;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Grupo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InscripcionMapper implements
        ResponseMapper<InscripcionResponse, Inscripcion> {

    private final GrupoMapper grupoMapper;

    public Inscripcion requestAEntidad(
            InscripcionRequest request, Alumno alumno, Grupo grupo) {

        return request == null
                ? null
                : Inscripcion.create(
                alumno,
                grupo);
    }

    @Override
    public InscripcionResponse entidadAResponse(Inscripcion inscripcion) {

        return inscripcion == null
                ? null
                : new InscripcionResponse(
                inscripcion.getId(),

                new DatosAlumno(
                        inscripcion.getAlumno().getNombre(),
                        inscripcion.getAlumno().getApellidoPaterno(),
                        inscripcion.getAlumno().getApellidoMaterno(),
                        inscripcion.getAlumno().getMatricula()),

                grupoMapper.entidadADatos(inscripcion.getGrupo()));
    }
}