package com.example.escuela.Services;

import com.example.escuela.dto.Inscripcion.InscripcionRequest;
import com.example.escuela.dto.Inscripcion.InscripcionResponse;
import com.example.escuela.dto.datos.DatosAlumno;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Maestro;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.InscripcionMapper;
import com.example.escuela.repositories.AlumnoRepository;
import com.example.escuela.repositories.GrupoRepository;
import com.example.escuela.repositories.InscripcionRepository;
import com.example.escuela.repositories.CalificacionRepository;
import com.example.escuela.services.inscripciones.InscripcionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InscripcionServiceTest {

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CalificacionRepository calificacionRepository;

    @Mock
    private InscripcionMapper inscripcionMapper;

    @InjectMocks
    private InscripcionServiceImpl inscripcionService;

    private Alumno alumno;
    private Grupo grupo;
    private Grupo otroGrupo;
    private Inscripcion inscripcion;

    private InscripcionRequest inscripcionRequest;
    private InscripcionResponse inscripcionResponse;

    private DatosAlumno datosAlumno;
    private DatosGrupoResumen datosGrupo;

    @BeforeEach
    void setUp() {

        alumno = Alumno.crear(
                "Juan",
                "Garcia",
                "Lopez");

        alumno.asignarDatosAcademicos(
                "juan.garcia@alumnos.com",
                "A202600001");

        Curso curso = Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        Maestro maestro = Maestro.create(
                "Pedro",
                "Ramirez",
                "Martinez",
                "pedro@correo.com",
                "4271234567");

        Aula aula = Aula.create(
                "Aula 101", 30);

        grupo = Grupo.builder()
                .id(2L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-01")
                .build();

        otroGrupo = Grupo.builder()
                .id(3L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-02")
                .build();

        inscripcion = Inscripcion.builder()
                .id(1L)
                .alumno(alumno)
                .grupo(grupo)
                .fechaInscripcion(LocalDate.of(2026, 1, 15))
                .build();

        inscripcionRequest = new InscripcionRequest(
                1L, 2L);

        datosAlumno = new DatosAlumno(
                "Juan Garcia Lopez",
                "A202600001",
                "juan.garcia@alumnos.com",
                "10/01/2026");

        datosGrupo = new DatosGrupoResumen(
                "Programacion Java",
                "Pedro Ramirez Martinez",
                "Aula 101",
                "2026-01");

        inscripcionResponse = new InscripcionResponse(
                1L,
                datosAlumno,
                datosGrupo,
                null,
                "15/01/2026");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraInscripcion() {

        // Arrange
        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(grupoRepository.findById(2L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(
                1L, 2L))
                .thenReturn(false);

        when(inscripcionMapper.requestAEntidad(
                inscripcionRequest, alumno, grupo))
                .thenReturn(inscripcion);

        when(inscripcionMapper.entidadAResponse(inscripcion))
                .thenReturn(inscripcionResponse);

        // Act
        InscripcionResponse resultado =
                inscripcionService.registrar(inscripcionRequest);

        // Assert
        assertThat(resultado).isEqualTo(inscripcionResponse);
        assertThat(resultado.alumno()).isEqualTo(datosAlumno);
        assertThat(resultado.grupo()).isEqualTo(datosGrupo);
        assertThat(resultado.calificacion()).isNull();

        assertThat(inscripcion.getAlumno()).isSameAs(alumno);
        assertThat(inscripcion.getGrupo()).isSameAs(grupo);
        assertThat(inscripcion.getCalificacion()).isNull();

        verify(alumnoRepository).findById(1L);
        verify(grupoRepository).findById(2L);

        verify(inscripcionRepository)
                .existsByAlumnoIdAndGrupoId(1L, 2L);

        verify(inscripcionMapper).requestAEntidad(
                inscripcionRequest, alumno, grupo);

        verify(inscripcionRepository).saveAndFlush(inscripcion);
        verify(inscripcionMapper).entidadAResponse(inscripcion);
    }

    @Test
    void registrar_alumnoYGrupoDuplicados_lanzaConflictoException() {

        // Arrange
        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(grupoRepository.findById(2L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(
                1L, 2L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> inscripcionService.registrar(inscripcionRequest));

        assertThat(excepcion).hasMessage(
                "El alumno ya se encuentra inscrito en el grupo");

        verify(inscripcionRepository, never()).saveAndFlush(any());
        verifyNoInteractions(inscripcionMapper);
    }

    @Test
    void registrar_alumnoInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> inscripcionService.registrar(inscripcionRequest));

        verify(inscripcionRepository, never()).saveAndFlush(any());

        verifyNoInteractions(
                grupoRepository,
                inscripcionMapper);
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_inscripcionExistente_retornaInscripcion() {

        // Arrange
        when(inscripcionRepository.findById(1L))
                .thenReturn(Optional.of(inscripcion));

        when(inscripcionMapper.entidadAResponse(inscripcion))
                .thenReturn(inscripcionResponse);

        // Act
        InscripcionResponse resultado =
                inscripcionService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(inscripcionResponse);
        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.alumno()).isEqualTo(datosAlumno);
        assertThat(resultado.grupo()).isEqualTo(datosGrupo);
        assertThat(resultado.calificacion()).isNull();

        verify(inscripcionRepository).findById(1L);
        verify(inscripcionMapper).entidadAResponse(inscripcion);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(inscripcionRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> inscripcionService.obtenerPorId(99L));

        verify(inscripcionRepository, never()).saveAndFlush(any());
        verifyNoInteractions(inscripcionMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conInscripciones_retornaLista() {

        // Arrange
        when(inscripcionRepository.findAll())
                .thenReturn(List.of(inscripcion));

        when(inscripcionMapper.entidadAResponse(inscripcion))
                .thenReturn(inscripcionResponse);

        // Act
        List<InscripcionResponse> resultado =
                inscripcionService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0))
                .isEqualTo(inscripcionResponse);

        verify(inscripcionRepository).findAll();
        verify(inscripcionMapper).entidadAResponse(inscripcion);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(inscripcionRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> inscripcionService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(inscripcionRepository, never()).saveAndFlush(any());
        verifyNoInteractions(inscripcionMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_otroGrupoValido_actualizaInscripcion() {

        // Arrange
        InscripcionRequest request =
                new InscripcionRequest(1L, 3L);

        DatosGrupoResumen datosOtroGrupo =
                new DatosGrupoResumen(
                        "Programacion Java",
                        "Pedro Ramirez Martinez",
                        "Aula 101",
                        "2026-02");

        InscripcionResponse response = new InscripcionResponse(
                1L,
                datosAlumno,
                datosOtroGrupo,
                null,
                "15/01/2026");

        when(inscripcionRepository.findById(1L))
                .thenReturn(Optional.of(inscripcion));

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(grupoRepository.findById(3L))
                .thenReturn(Optional.of(otroGrupo));

        when(inscripcionRepository
                .existsByAlumnoIdAndGrupoIdAndIdNot(
                        1L, 3L, 1L))
                .thenReturn(false);

        when(inscripcionMapper.entidadAResponse(inscripcion))
                .thenReturn(response);

        // Act
        InscripcionResponse resultado =
                inscripcionService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(inscripcion.getAlumno()).isSameAs(alumno);
        assertThat(inscripcion.getGrupo()).isSameAs(otroGrupo);

        assertThat(inscripcion.getGrupo().getPeriodo())
                .isEqualTo("2026-02");

        assertThat(inscripcion.getFechaInscripcion())
                .isEqualTo(LocalDate.of(2026, 1, 15));

        verify(inscripcionRepository)
                .existsByAlumnoIdAndGrupoIdAndIdNot(
                        1L, 3L, 1L);

        verify(inscripcionRepository).saveAndFlush(inscripcion);
        verify(inscripcionMapper).entidadAResponse(inscripcion);
    }

    @Test
    void actualizar_combinacionYaExistente_lanzaConflictoException() {

        // Arrange
        InscripcionRequest request =
                new InscripcionRequest(1L, 3L);

        when(inscripcionRepository.findById(1L))
                .thenReturn(Optional.of(inscripcion));

        when(alumnoRepository.findById(1L))
                .thenReturn(Optional.of(alumno));

        when(grupoRepository.findById(3L))
                .thenReturn(Optional.of(otroGrupo));

        when(inscripcionRepository
                .existsByAlumnoIdAndGrupoIdAndIdNot(
                        1L, 3L, 1L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> inscripcionService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "El alumno ya se encuentra inscrito en el grupo");

        assertThat(inscripcion.getGrupo()).isSameAs(grupo);

        verify(inscripcionRepository, never()).saveAndFlush(any());
        verifyNoInteractions(inscripcionMapper);
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinCalificacion_eliminaInscripcion() {

        // Arrange
        when(inscripcionRepository.findById(1L))
                .thenReturn(Optional.of(inscripcion));

        when(calificacionRepository.existsByInscripcionId(1L))
                .thenReturn(false);

        // Act
        inscripcionService.eliminar(1L);

        // Assert
        verify(calificacionRepository)
                .existsByInscripcionId(1L);

        verify(inscripcionRepository).delete(inscripcion);
        verify(inscripcionRepository).flush();
    }

    @Test
    void eliminar_conCalificacion_lanzaEntidadRelacionadaException() {

        // Arrange
        when(inscripcionRepository.findById(1L))
                .thenReturn(Optional.of(inscripcion));

        when(calificacionRepository.existsByInscripcionId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException excepcion = assertThrows(
                EntidadRelacionadaException.class,
                () -> inscripcionService.eliminar(1L));

        assertThat(excepcion).hasMessage(
                "No se puede eliminar la inscripción ya que "
                        + "tiene una calificación asociada");

        verify(inscripcionRepository, never()).delete(any());
        verify(inscripcionRepository, never()).flush();
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }
}