package com.example.escuela.Services;

import com.example.escuela.dto.Calificacion.CalificacionRequest;
import com.example.escuela.dto.Calificacion.CalificacionResponse;
import com.example.escuela.dto.datos.DatosAlumno;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import com.example.escuela.dto.datos.DatosInscripcion;
import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Maestro;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.entities.Calificacion;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.CalificacionMapper;
import com.example.escuela.repositories.CalificacionRepository;
import com.example.escuela.repositories.InscripcionRepository;
import com.example.escuela.services.calificaciones.CalificacionServiceImpl;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalificacionServiceTest {

    @Mock
    private CalificacionRepository calificacionRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private CalificacionMapper calificacionMapper;

    @InjectMocks
    private CalificacionServiceImpl calificacionService;

    private Inscripcion inscripcion;
    private Calificacion calificacion;

    private CalificacionRequest calificacionRequest;
    private CalificacionResponse calificacionResponse;

    private DatosInscripcion datosInscripcion;

    @BeforeEach
    void setUp() {

        Alumno alumno = Alumno.crear(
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

        Grupo grupo = Grupo.builder()
                .id(1L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-01")
                .build();

        inscripcion = Inscripcion.builder()
                .id(2L)
                .alumno(alumno)
                .grupo(grupo)
                .fechaInscripcion(LocalDate.of(2026, 1, 15))
                .build();

        calificacion = Calificacion.builder()
                .id(1L)
                .inscripcion(inscripcion)
                .calificacion(new BigDecimal("8.5"))
                .fechaRegistro(LocalDate.of(2026, 2, 11))
                .build();

        calificacionRequest = new CalificacionRequest(
                2L,
                new BigDecimal("8.5"));

        DatosAlumno datosAlumno = new DatosAlumno(
                "Juan Garcia Lopez",
                "A202600001",
                "juan.garcia@alumnos.com",
                "10/01/2026");

        DatosGrupoResumen datosGrupo =
                new DatosGrupoResumen(
                        "Programacion Java",
                        "Pedro Ramirez Martinez",
                        "Aula 101",
                        "2026-01");

        datosInscripcion = new DatosInscripcion(
                datosAlumno,
                datosGrupo,
                "15/01/2026");

        calificacionResponse = new CalificacionResponse(
                1L,
                datosInscripcion,
                new BigDecimal("8.5"),
                "11/02/2026");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraCalificacion() {

        // Arrange
        when(inscripcionRepository.findById(2L))
                .thenReturn(Optional.of(inscripcion));

        when(calificacionRepository.existsByInscripcionId(2L))
                .thenReturn(false);

        when(calificacionMapper.requestAEntidad(
                calificacionRequest, inscripcion))
                .thenReturn(calificacion);

        when(calificacionMapper.entidadAResponse(calificacion))
                .thenReturn(calificacionResponse);

        // Act
        CalificacionResponse resultado =
                calificacionService.registrar(calificacionRequest);

        // Assert
        assertThat(resultado).isEqualTo(calificacionResponse);

        assertThat(resultado.calificacion())
                .isEqualByComparingTo("8.5");

        assertThat(calificacion.getInscripcion())
                .isSameAs(inscripcion);

        verify(inscripcionRepository).findById(2L);

        verify(calificacionRepository)
                .existsByInscripcionId(2L);

        verify(calificacionMapper).requestAEntidad(
                calificacionRequest, inscripcion);

        verify(calificacionRepository)
                .saveAndFlush(calificacion);

        verify(calificacionMapper)
                .entidadAResponse(calificacion);
    }

    @Test
    void registrar_inscripcionYaCalificada_lanzaConflictoException() {

        // Arrange
        when(inscripcionRepository.findById(2L))
                .thenReturn(Optional.of(inscripcion));

        when(calificacionRepository.existsByInscripcionId(2L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> calificacionService.registrar(calificacionRequest));

        assertThat(excepcion).hasMessage(
                "La inscripción ya tiene una calificación registrada");

        verify(calificacionRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(calificacionMapper);
    }

    @Test
    void registrar_inscripcionInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(inscripcionRepository.findById(2L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> calificacionService.registrar(calificacionRequest));

        verify(calificacionRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(calificacionMapper);
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_calificacionExistente_retornaCalificacion() {

        // Arrange
        when(calificacionRepository.findById(1L))
                .thenReturn(Optional.of(calificacion));

        when(calificacionMapper.entidadAResponse(calificacion))
                .thenReturn(calificacionResponse);

        // Act
        CalificacionResponse resultado =
                calificacionService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(calificacionResponse);
        assertThat(resultado.id()).isEqualTo(1L);

        assertThat(resultado.calificacion())
                .isEqualByComparingTo("8.5");

        assertThat(resultado.inscripcion())
                .isEqualTo(datosInscripcion);

        verify(calificacionRepository).findById(1L);

        verify(calificacionMapper)
                .entidadAResponse(calificacion);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(calificacionRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> calificacionService.obtenerPorId(99L));

        verify(calificacionRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(calificacionMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conCalificaciones_retornaLista() {

        // Arrange
        when(calificacionRepository.findAll())
                .thenReturn(List.of(calificacion));

        when(calificacionMapper.entidadAResponse(calificacion))
                .thenReturn(calificacionResponse);

        // Act
        List<CalificacionResponse> resultado =
                calificacionService.listar();

        // Assert
        assertThat(resultado).hasSize(1);

        assertThat(resultado.get(0))
                .isEqualTo(calificacionResponse);

        verify(calificacionRepository).findAll();

        verify(calificacionMapper)
                .entidadAResponse(calificacion);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(calificacionRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> calificacionService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(calificacionRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(calificacionMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_valorValido_actualizaCalificacion() {

        // Arrange
        CalificacionRequest request =
                new CalificacionRequest(
                        2L,
                        new BigDecimal("9.5"));

        CalificacionResponse response =
                new CalificacionResponse(
                        1L,
                        datosInscripcion,
                        new BigDecimal("9.5"),
                        "11/02/2026");

        when(calificacionRepository.findById(1L))
                .thenReturn(Optional.of(calificacion));

        when(calificacionMapper.entidadAResponse(calificacion))
                .thenReturn(response);

        // Act
        CalificacionResponse resultado =
                calificacionService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(resultado.calificacion())
                .isEqualByComparingTo("9.5");

        assertThat(calificacion.getCalificacion())
                .isEqualByComparingTo("9.5");

        assertThat(calificacion.getInscripcion())
                .isSameAs(inscripcion);

        assertThat(calificacion.getFechaRegistro())
                .isEqualTo(LocalDate.of(2026, 2, 11));

        verify(calificacionRepository)
                .saveAndFlush(calificacion);

        verify(calificacionMapper)
                .entidadAResponse(calificacion);

        verifyNoInteractions(inscripcionRepository);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(calificacionRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> calificacionService.actualizar(
                        calificacionRequest, 99L));

        verify(calificacionRepository, never())
                .saveAndFlush(any());

        verifyNoInteractions(calificacionMapper);
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_calificacionExistente_eliminaCalificacion() {

        // Arrange
        when(calificacionRepository.findById(1L))
                .thenReturn(Optional.of(calificacion));

        // Act
        calificacionService.eliminar(1L);

        // Assert
        verify(calificacionRepository).findById(1L);
        verify(calificacionRepository).delete(calificacion);
        verify(calificacionRepository).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(calificacionRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> calificacionService.eliminar(99L));

        verify(calificacionRepository, never()).delete(any());
        verify(calificacionRepository, never()).flush();

        verify(calificacionRepository, never())
                .saveAndFlush(any());
    }
}