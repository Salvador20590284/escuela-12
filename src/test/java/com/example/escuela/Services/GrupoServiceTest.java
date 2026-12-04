package com.example.escuela.Services;

import com.example.escuela.dto.Grupo.GrupoRequest;
import com.example.escuela.dto.Grupo.GrupoResponse;
import com.example.escuela.dto.datos.DatosAula;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.dto.datos.DatosMaestro;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.GrupoMapper;
import com.example.escuela.repositories.*;
import com.example.escuela.services.grupos.GrupoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
class GrupoServiceTest {

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private AulaRepository aulaRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private GrupoMapper grupoMapper;

    @InjectMocks
    private GrupoServiceImpl grupoService;

    private Grupo grupo;
    private Curso curso;
    private Maestro maestro;
    private Aula aula;

    private GrupoRequest grupoRequest;
    private GrupoResponse grupoResponse;

    private DatosCurso datosCurso;
    private DatosMaestro datosMaestro;
    private DatosAula datosAula;

    @BeforeEach
    void setUp() {

        curso = Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        maestro = Maestro.create(
                "Juan",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");

        aula = Aula.create(
                "Aula 101", 30);

        grupo = Grupo.builder()
                .id(1L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-01")
                .build();

        grupoRequest = new GrupoRequest(
                1L, 2L, 3L, "2026-01");

        datosCurso = new DatosCurso(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        datosMaestro = new DatosMaestro(
                "Juan Garcia Lopez",
                "juan@correo.com",
                "4271234567");

        datosAula = new DatosAula(
                "Aula 101", 30);

        grupoResponse = new GrupoResponse(
                1L,
                datosCurso,
                datosMaestro,
                datosAula,
                List.of(),
                "2026-01");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraGrupo() {

        // Arrange
        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.of(maestro));

        when(aulaRepository.findById(3L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                        1L, 2L, 3L, "2026-01"))
                .thenReturn(false);

        when(grupoMapper.requestAEntidad(
                grupoRequest, curso, maestro, aula))
                .thenReturn(grupo);

        when(grupoMapper.entidadAResponse(grupo))
                .thenReturn(grupoResponse);

        // Act
        GrupoResponse resultado =
                grupoService.registrar(grupoRequest);

        // Assert
        assertThat(resultado).isEqualTo(grupoResponse);
        assertThat(resultado.curso()).isEqualTo(datosCurso);
        assertThat(resultado.maestro()).isEqualTo(datosMaestro);
        assertThat(resultado.aula()).isEqualTo(datosAula);

        verify(cursoRepository).findById(1L);
        verify(maestroRepository).findById(2L);
        verify(aulaRepository).findById(3L);

        verify(grupoMapper).requestAEntidad(
                grupoRequest, curso, maestro, aula);

        verify(grupoRepository).saveAndFlush(grupo);
        verify(grupoMapper).entidadAResponse(grupo);
    }

    @Test
    void registrar_periodoFormatoValido_registraGrupo() {

        // Arrange
        Grupo grupoValido = Grupo.create(
                curso, maestro, aula, "2026-01");

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.of(maestro));

        when(aulaRepository.findById(3L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                        1L, 2L, 3L, "2026-01"))
                .thenReturn(false);

        when(grupoMapper.requestAEntidad(
                grupoRequest, curso, maestro, aula))
                .thenReturn(grupoValido);

        when(grupoMapper.entidadAResponse(grupoValido))
                .thenReturn(grupoResponse);

        // Act
        GrupoResponse resultado =
                grupoService.registrar(grupoRequest);

        // Assert
        assertThat(resultado.periodo()).isEqualTo("2026-01");
        assertThat(grupoValido.getPeriodo()).isEqualTo("2026-01");

        verify(grupoRepository).saveAndFlush(grupoValido);
    }

    @Test
    void registrar_combinacionDuplicada_lanzaConflictoException() {

        // Arrange
        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.of(maestro));

        when(aulaRepository.findById(3L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                        1L, 2L, 3L, "2026-01"))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> grupoService.registrar(grupoRequest));

        assertThat(excepcion).hasMessage(
                "Ya existe un grupo con el mismo curso, "
                        + "maestro, aula y periodo");

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(grupoMapper);
    }

    @Test
    void registrar_cursoInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(cursoRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> grupoService.registrar(grupoRequest));

        verify(grupoRepository, never()).saveAndFlush(any());

        verifyNoInteractions(
                maestroRepository,
                aulaRepository,
                grupoMapper);
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_grupoExistente_retornaGrupoConHorarios() {

        // Arrange
        GrupoResponse response = new GrupoResponse(
                1L,
                datosCurso,
                datosMaestro,
                datosAula,
                List.of(
                        "Lunes 08:00 - 10:00",
                        "Miercoles 08:00 - 10:00"),
                "2026-01");

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(grupoMapper.entidadAResponse(grupo))
                .thenReturn(response);

        // Act
        GrupoResponse resultado =
                grupoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(resultado.horarios())
                .containsExactly(
                        "Lunes 08:00 - 10:00",
                        "Miercoles 08:00 - 10:00");

        verify(grupoRepository).findById(1L);
        verify(grupoMapper).entidadAResponse(grupo);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(grupoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> grupoService.obtenerPorId(99L));

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(grupoMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conGrupos_retornaLista() {

        // Arrange
        when(grupoRepository.findAll())
                .thenReturn(List.of(grupo));

        when(grupoMapper.entidadAResponse(grupo))
                .thenReturn(grupoResponse);

        // Act
        List<GrupoResponse> resultado =
                grupoService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0)).isEqualTo(grupoResponse);

        verify(grupoRepository).findAll();
        verify(grupoMapper).entidadAResponse(grupo);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(grupoRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> grupoService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(grupoMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaGrupo() {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                1L, 2L, 3L, "2026-02");

        GrupoResponse response = new GrupoResponse(
                1L,
                datosCurso,
                datosMaestro,
                datosAula,
                List.of(),
                "2026-02");

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.of(maestro));

        when(aulaRepository.findById(3L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                        1L, 2L, 3L, "2026-02", 1L))
                .thenReturn(false);

        when(grupoMapper.entidadAResponse(grupo))
                .thenReturn(response);

        // Act
        GrupoResponse resultado =
                grupoService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);
        assertThat(grupo.getPeriodo()).isEqualTo("2026-02");
        assertThat(grupo.getCurso()).isSameAs(curso);
        assertThat(grupo.getMaestro()).isSameAs(maestro);
        assertThat(grupo.getAula()).isSameAs(aula);

        verify(grupoRepository)
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                        1L, 2L, 3L, "2026-02", 1L);

        verify(grupoRepository).saveAndFlush(grupo);
        verify(grupoMapper).entidadAResponse(grupo);
    }

    @Test
    void actualizar_combinacionDeOtroGrupo_lanzaConflictoException() {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                1L, 2L, 3L, "2026-02");

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(maestroRepository.findById(2L))
                .thenReturn(Optional.of(maestro));

        when(aulaRepository.findById(3L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository
                .existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                        1L, 2L, 3L, "2026-02", 1L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> grupoService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "Ya existe un grupo con el mismo curso, "
                        + "maestro, aula y periodo");

        assertThat(grupo.getPeriodo()).isEqualTo("2026-01");

        verify(grupoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(grupoMapper);
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinInscripcionesNiHorarios_eliminaGrupo() {

        // Arrange
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByGrupoId(1L))
                .thenReturn(false);

        when(horarioRepository.existsByGrupoId(1L))
                .thenReturn(false);

        // Act
        grupoService.eliminar(1L);

        // Assert
        verify(inscripcionRepository).existsByGrupoId(1L);
        verify(horarioRepository).existsByGrupoId(1L);
        verify(grupoRepository).delete(grupo);
        verify(grupoRepository).flush();
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {

        // Arrange
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByGrupoId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException excepcion = assertThrows(
                EntidadRelacionadaException.class,
                () -> grupoService.eliminar(1L));

        assertThat(excepcion).hasMessage(
                "No se puede eliminar el grupo ya que "
                        + "tiene inscripciones u horarios asignados");

        verify(grupoRepository, never()).delete(any());
        verify(grupoRepository, never()).flush();
        verify(grupoRepository, never()).saveAndFlush(any());

        verifyNoInteractions(horarioRepository);
    }

    @Test
    void eliminar_conHorarios_lanzaEntidadRelacionadaException() {

        // Arrange
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(inscripcionRepository.existsByGrupoId(1L))
                .thenReturn(false);

        when(horarioRepository.existsByGrupoId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException excepcion = assertThrows(
                EntidadRelacionadaException.class,
                () -> grupoService.eliminar(1L));

        assertThat(excepcion).hasMessage(
                "No se puede eliminar el grupo ya que "
                        + "tiene inscripciones u horarios asignados");

        verify(grupoRepository, never()).delete(any());
        verify(grupoRepository, never()).flush();
        verify(grupoRepository, never()).saveAndFlush(any());
    }
}