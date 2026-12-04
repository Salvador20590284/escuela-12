package com.example.escuela.Services;

import com.example.escuela.dto.Curso.CursoRequest;
import com.example.escuela.dto.Curso.CursoResponse;
import com.example.escuela.entities.Curso;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.CursoMapper;
import com.example.escuela.repositories.CursoRepository;
import com.example.escuela.repositories.GrupoRepository;
import com.example.escuela.services.cursos.CursoServiceImpl;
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
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CursoMapper cursoMapper;

    @InjectMocks
    private CursoServiceImpl cursoService;

    private Curso curso;
    private CursoRequest cursoRequest;
    private CursoResponse cursoResponse;

    @BeforeEach
    void setUp() {

        curso = Curso.builder()
                .id(1L)
                .nombre("Programacion Java")
                .descripcion("Fundamentos de Java")
                .creditos(5)
                .build();

        cursoRequest = new CursoRequest(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        cursoResponse = new CursoResponse(
                1L,
                "Programacion Java",
                "Fundamentos de Java",
                5);
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraCurso() {

        // Arrange
        when(cursoRepository.existsByNombreIgnoreCase(
                cursoRequest.nombre()))
                .thenReturn(false);

        when(cursoMapper.requestAEntidad(cursoRequest))
                .thenReturn(curso);

        when(cursoMapper.entidadAResponse(curso))
                .thenReturn(cursoResponse);

        // Act
        CursoResponse resultado =
                cursoService.registrar(cursoRequest);

        // Assert
        assertThat(resultado).isEqualTo(cursoResponse);

        verify(cursoRepository)
                .existsByNombreIgnoreCase(cursoRequest.nombre());

        verify(cursoMapper).requestAEntidad(cursoRequest);
        verify(cursoRepository).saveAndFlush(curso);
        verify(cursoMapper).entidadAResponse(curso);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {

        // Arrange
        when(cursoRepository.existsByNombreIgnoreCase(
                cursoRequest.nombre()))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> cursoService.registrar(cursoRequest));

        assertThat(excepcion).hasMessage(
                "Ya existe un curso con el nombre: "
                        + cursoRequest.nombre());

        verify(cursoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(cursoMapper);
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_cursoExistente_retornaCurso() {

        // Arrange
        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(cursoMapper.entidadAResponse(curso))
                .thenReturn(cursoResponse);

        // Act
        CursoResponse resultado =
                cursoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(cursoResponse);
        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.nombre()).isEqualTo("Programacion Java");
        assertThat(resultado.descripcion()).isEqualTo("Fundamentos de Java");
        assertThat(resultado.creditos()).isEqualTo(5);

        verify(cursoRepository).findById(1L);
        verify(cursoMapper).entidadAResponse(curso);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(cursoRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> cursoService.obtenerPorId(99L));

        verify(cursoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(cursoMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conCursos_retornaLista() {

        // Arrange
        when(cursoRepository.findAll())
                .thenReturn(List.of(curso));

        when(cursoMapper.entidadAResponse(curso))
                .thenReturn(cursoResponse);

        // Act
        List<CursoResponse> resultado =
                cursoService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0)).isEqualTo(cursoResponse);

        verify(cursoRepository).findAll();
        verify(cursoMapper).entidadAResponse(curso);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(cursoRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> cursoService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(cursoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(cursoMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_mismoNombrePropio_noLanzaConflicto() {

        // Arrange
        CursoRequest request = new CursoRequest(
                "Programacion Java",
                "Programacion avanzada con Java",
                6);

        CursoResponse response = new CursoResponse(
                1L,
                "Programacion Java",
                "Programacion avanzada con Java",
                6);

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L))
                .thenReturn(false);

        when(cursoMapper.entidadAResponse(curso))
                .thenReturn(response);

        // Act
        CursoResponse resultado =
                cursoService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(curso.getNombre())
                .isEqualTo("Programacion Java");

        assertThat(curso.getDescripcion())
                .isEqualTo("Programacion avanzada con Java");

        assertThat(curso.getCreditos()).isEqualTo(6);

        verify(cursoRepository)
                .existsByNombreIgnoreCaseAndIdNot(
                        request.nombre(), 1L);

        verify(cursoRepository).saveAndFlush(curso);
        verify(cursoMapper).entidadAResponse(curso);
    }

    @Test
    void actualizar_nombreDeOtroCurso_lanzaConflictoException() {

        // Arrange
        CursoRequest request = new CursoRequest(
                "Bases de Datos",
                "Fundamentos de SQL",
                6);

        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> cursoService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "Ya existe un curso con el nombre: "
                        + request.nombre());

        assertThat(curso.getNombre())
                .isEqualTo("Programacion Java");

        assertThat(curso.getDescripcion())
                .isEqualTo("Fundamentos de Java");

        assertThat(curso.getCreditos()).isEqualTo(5);

        verify(cursoRepository, never()).saveAndFlush(any());
        verifyNoInteractions(cursoMapper);
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinGrupos_eliminaCurso() {

        // Arrange
        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(grupoRepository.existsByCursoId(1L))
                .thenReturn(false);

        // Act
        cursoService.eliminar(1L);

        // Assert
        verify(grupoRepository).existsByCursoId(1L);
        verify(cursoRepository).delete(curso);
        verify(cursoRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {

        // Arrange
        when(cursoRepository.findById(1L))
                .thenReturn(Optional.of(curso));

        when(grupoRepository.existsByCursoId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException excepcion = assertThrows(
                EntidadRelacionadaException.class,
                () -> cursoService.eliminar(1L));

        assertThat(excepcion).hasMessage(
                "No se puede eliminar el curso ya que "
                        + "tiene grupos asignados");

        verify(cursoRepository, never()).delete(any());
        verify(cursoRepository, never()).flush();
        verify(cursoRepository, never()).saveAndFlush(any());
    }
}