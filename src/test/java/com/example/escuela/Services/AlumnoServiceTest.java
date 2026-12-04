package com.example.escuela.Services;

import com.example.escuela.dto.Alumno.AlumnoRequest;
import com.example.escuela.dto.Alumno.AlumnoResponse;
import com.example.escuela.dto.datos.DatosCalificacion;
import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Calificacion;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.AlumnoMapper;
import com.example.escuela.repositories.AlumnoRepository;
import com.example.escuela.repositories.InscripcionRepository;
import com.example.escuela.services.alumnos.AlumnoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlumnoServiceTest {

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private AlumnoMapper alumnoMapper;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @InjectMocks
    private AlumnoServiceImpl alumnoService;

    private Alumno alumno;
    private AlumnoResponse alumnoResponse;

    @BeforeEach
    void setUp() {

        alumno = Alumno.builder()
                .id(1L)
                .nombre("Juan")
                .apellidoPaterno("Garcia")
                .apellidoMaterno("Lopez")
                .email("juan.garcia@alumnos.com")
                .matricula("A202600001")
                .fechaIngreso(LocalDate.of(2026, 1, 15))
                .build();

        alumnoResponse = new AlumnoResponse(
                1L,
                "Juan Garcia Lopez",
                "juan.garcia@alumnos.com",
                "A202600001",
                "15/01/2026",
                List.of(),
                new BigDecimal("0.00"));
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_generaMatriculaYEmail() {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Juan", "Garcia", "Lopez");

        String email = "juan.garcia@alumnos.com";
        String matricula = "A202600001";

        when(alumnoRepository.generarEmail(
                "Juan", "Garcia", "Lopez"))
                .thenReturn(email);

        when(alumnoRepository.generarMatricula(
                "Juan", "Garcia", "Lopez"))
                .thenReturn(matricula);

        when(alumnoMapper.requestAEntidad(
                request, email, matricula))
                .thenReturn(alumno);

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(alumnoResponse);

        // Act
        AlumnoResponse resultado = alumnoService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(alumnoResponse);
        assertThat(resultado.email()).isEqualTo(email);
        assertThat(resultado.matricula()).isEqualTo(matricula);

        verify(alumnoRepository).generarEmail(
                "Juan", "Garcia", "Lopez");

        verify(alumnoRepository).generarMatricula(
                "Juan", "Garcia", "Lopez");

        verify(alumnoMapper).requestAEntidad(
                request, email, matricula);

        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void registrar_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "", "Garcia", "Lopez");

        String email = "garcia@alumnos.com";
        String matricula = "A202600001";

        when(alumnoRepository.generarEmail(
                "", "Garcia", "Lopez"))
                .thenReturn(email);

        when(alumnoRepository.generarMatricula(
                "", "Garcia", "Lopez"))
                .thenReturn(matricula);

        when(alumnoMapper.requestAEntidad(
                request, email, matricula))
                .thenThrow(new DatoInvalidoException(
                        "El nombre es requerido"));

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> alumnoService.registrar(request));

        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_alumnoExistente_retornaAlumnoConPromedio() {

        // Arrange
        alumno.getInscripciones().add(
                crearInscripcionConCalificacion(
                        alumno, new BigDecimal("8.0")));

        alumno.getInscripciones().add(
                crearInscripcionConCalificacion(
                        alumno, new BigDecimal("10.0")));

        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Juan Garcia Lopez",
                "juan.garcia@alumnos.com",
                "A202600001",
                "15/01/2026",
                List.of(
                        new DatosCalificacion(
                                "Programacion Java",
                                "2026-01",
                                new BigDecimal("8.0")),
                        new DatosCalificacion(
                                "Programacion Java",
                                "2026-01",
                                new BigDecimal("10.0"))
                ),
                new BigDecimal("9.00"));

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado = alumnoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(response);
        assertThat(resultado.calificaciones()).hasSize(2);
        assertThat(resultado.promedio()).isEqualByComparingTo("9.00");
        assertThat(alumno.calcularPromedio()).isEqualByComparingTo("9.00");

        verify(alumnoRepository).findById(1L);
        verify(alumnoMapper).entidadAResponse(alumno);
    }

    @Test
    void obtenerPorId_sinCalificaciones_retornaPromedioCero() {

        // Arrange
        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(alumnoResponse);

        // Act
        AlumnoResponse resultado = alumnoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado.calificaciones()).isEmpty();
        assertThat(resultado.promedio()).isEqualByComparingTo("0.00");
        assertThat(alumno.calcularPromedio()).isEqualByComparingTo("0.00");

        verify(alumnoMapper).entidadAResponse(alumno);
    }

    @Test
    void obtenerPorId_conCalificacionesNulas_ignoraNulosEnPromedio() {

        // Arrange
        alumno.getInscripciones().add(
                crearInscripcionConCalificacion(
                        alumno, new BigDecimal("8.0")));

        alumno.getInscripciones().add(
                crearInscripcionConCalificacion(
                        alumno, new BigDecimal("10.0")));

        alumno.getInscripciones().add(
                Inscripcion.create(alumno, crearGrupo()));

        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Juan Garcia Lopez",
                "juan.garcia@alumnos.com",
                "A202600001",
                "15/01/2026",
                List.of(
                        new DatosCalificacion(
                                "Programacion Java",
                                "2026-01",
                                new BigDecimal("8.0")),
                        new DatosCalificacion(
                                "Programacion Java",
                                "2026-01",
                                new BigDecimal("10.0")),
                        new DatosCalificacion(
                                "Programacion Java",
                                "2026-01",
                                null)
                ),
                new BigDecimal("9.00"));

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado = alumnoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado.promedio()).isEqualByComparingTo("9.00");
        assertThat(resultado.calificaciones()).hasSize(3);
        assertThat(resultado.calificaciones().get(2).calificacion())
                .isNull();

        assertThat(alumno.calcularPromedio())
                .isEqualByComparingTo("9.00");

        verify(alumnoMapper).entidadAResponse(alumno);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(alumnoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> alumnoService.obtenerPorId(99L));

        verify(alumnoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(alumnoMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conAlumnos_retornaLista() {

        // Arrange
        when(alumnoRepository.findAll())
                .thenReturn(List.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(alumnoResponse);

        // Act
        List<AlumnoResponse> resultado = alumnoService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0)).isEqualTo(alumnoResponse);

        verify(alumnoRepository).findAll();
        verify(alumnoMapper).entidadAResponse(alumno);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(alumnoRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> alumnoService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(alumnoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(alumnoMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_cambiaNombre_regeneraMatriculaYEmail() {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Pedro", "Garcia", "Lopez");

        String nuevoEmail = "pedro.garcia@alumnos.com";
        String nuevaMatricula = "A202600002";

        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Pedro Garcia Lopez",
                nuevoEmail,
                nuevaMatricula,
                "15/01/2026",
                List.of(),
                new BigDecimal("0.00"));

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoRepository.generarEmail(
                "Pedro", "Garcia", "Lopez"))
                .thenReturn(nuevoEmail);

        when(alumnoRepository.generarMatricula(
                "Pedro", "Garcia", "Lopez"))
                .thenReturn(nuevaMatricula);

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado =
                alumnoService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(alumno.getNombre()).isEqualTo("Pedro");
        assertThat(alumno.getEmail()).isEqualTo(nuevoEmail);
        assertThat(alumno.getMatricula()).isEqualTo(nuevaMatricula);

        verify(alumnoRepository).generarEmail(
                "Pedro", "Garcia", "Lopez");

        verify(alumnoRepository).generarMatricula(
                "Pedro", "Garcia", "Lopez");

        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void actualizar_cambiaSoloApellidoMaterno_regeneraMatriculaYEmail() {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Juan", "Garcia", "Ramirez");

        String nuevoEmail = "juan.ramirez@alumnos.com";
        String nuevaMatricula = "A202600003";

        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Juan Garcia Ramirez",
                nuevoEmail,
                nuevaMatricula,
                "15/01/2026",
                List.of(),
                new BigDecimal("0.00"));

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoRepository.generarEmail(
                "Juan", "Garcia", "Ramirez"))
                .thenReturn(nuevoEmail);

        when(alumnoRepository.generarMatricula(
                "Juan", "Garcia", "Ramirez"))
                .thenReturn(nuevaMatricula);

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(response);

        // Act
        AlumnoResponse resultado =
                alumnoService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(alumno.getNombre()).isEqualTo("Juan");
        assertThat(alumno.getApellidoPaterno()).isEqualTo("Garcia");
        assertThat(alumno.getApellidoMaterno()).isEqualTo("Ramirez");
        assertThat(alumno.getEmail()).isEqualTo(nuevoEmail);
        assertThat(alumno.getMatricula()).isEqualTo(nuevaMatricula);

        verify(alumnoRepository).generarEmail(
                "Juan", "Garcia", "Ramirez");

        verify(alumnoRepository).generarMatricula(
                "Juan", "Garcia", "Ramirez");

        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void actualizar_sinCambiosEnDatos_noRegeneraNiGuarda() {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Juan", "Garcia", "Lopez");

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(alumnoMapper.entidadAResponse(alumno))
                .thenReturn(alumnoResponse);

        // Act
        AlumnoResponse resultado =
                alumnoService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(alumnoResponse);

        assertThat(alumno.getEmail())
                .isEqualTo("juan.garcia@alumnos.com");

        assertThat(alumno.getMatricula())
                .isEqualTo("A202600001");

        verify(alumnoRepository, never()).generarEmail(
                anyString(), anyString(), anyString());

        verify(alumnoRepository, never()).generarMatricula(
                anyString(), anyString(), anyString());

        verify(alumnoRepository, never()).saveAndFlush(any());

        verify(alumnoMapper).entidadAResponse(alumno);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Pedro", "Garcia", "Lopez");

        when(alumnoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> alumnoService.actualizar(request, 99L));

        verify(alumnoRepository, never()).saveAndFlush(any());

        verify(alumnoRepository, never()).generarEmail(
                anyString(), anyString(), anyString());

        verify(alumnoRepository, never()).generarMatricula(
                anyString(), anyString(), anyString());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinInscripciones_eliminaAlumno() {

        // Arrange
        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(inscripcionRepository.existsByAlumnoId(1L))
                .thenReturn(false);

        // Act
        alumnoService.eliminar(1L);

        // Assert
        verify(inscripcionRepository).existsByAlumnoId(1L);
        verify(alumnoRepository).delete(alumno);
        verify(alumnoRepository).flush();
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {

        // Arrange
        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(inscripcionRepository.existsByAlumnoId(1L))
                .thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class,
                () -> alumnoService.eliminar(1L));

        verify(alumnoRepository, never()).delete(any());
        verify(alumnoRepository, never()).flush();
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    // ---------- Métodos auxiliares ----------

    private Grupo crearGrupo() {

        Curso curso = Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        Maestro maestro = Maestro.create(
                "Pedro",
                "Hernandez",
                "Ramirez",
                "pedro@correo.com",
                "4271234567");

        Aula aula = Aula.create("Aula 101", 30);

        return Grupo.create(
                curso, maestro, aula, "2026-01");
    }

    private Inscripcion crearInscripcionConCalificacion(
            Alumno alumno, BigDecimal valor) {

        Inscripcion inscripcion = Inscripcion.create(
                alumno, crearGrupo());

        Calificacion calificacion = Calificacion.create(
                inscripcion, valor);

        return Inscripcion.builder()
                .alumno(alumno)
                .grupo(inscripcion.getGrupo())
                .fechaInscripcion(inscripcion.getFechaInscripcion())
                .calificacion(calificacion)
                .build();
    }
}