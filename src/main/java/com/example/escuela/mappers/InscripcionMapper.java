package com.example.escuela.mappers;

import com.example.escuela.dto.Inscripcion.InscripcionRequest;
import com.example.escuela.dto.Inscripcion.InscripcionResponse;
import com.example.escuela.dto.datos.DatosInscripcion;
import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InscripcionMapper implements
        ResponseMapper<InscripcionResponse, Inscripcion> {

    private final AlumnoMapper alumnoMapper;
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

        if (inscripcion == null) return null;

        DatosInscripcion datos = entidadADatosInscripcion(inscripcion);

        return new InscripcionResponse(
                inscripcion.getId(),
                datos.alumno(),
                datos.grupo(),
                inscripcion.getCalificacion() != null
                        ? inscripcion.getCalificacion().getCalificacion()
                        : null,
                datos.fechaInscripcion());
    }

    public DatosInscripcion entidadADatosInscripcion(Inscripcion inscripcion) {

        return inscripcion == null
                ? null
                : new DatosInscripcion(
                alumnoMapper.entidadADatosAlumno(inscripcion.getAlumno()),
                grupoMapper.entidadADatosGrupoResumen(inscripcion.getGrupo()),
                StringCustomUtils.localDateAString(
                        inscripcion.getFechaInscripcion()));
    }
}