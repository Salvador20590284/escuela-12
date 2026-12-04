package com.example.escuela.Services;

import com.example.escuela.dto.Maestro.MaestroRequest;
import com.example.escuela.dto.Maestro.MaestroResponse;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.MaestroMapper;
import com.example.escuela.repositories.GrupoRepository;
import com.example.escuela.repositories.MaestroRepository;
import com.example.escuela.services.maestros.MaestroServiceImpl;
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
class MaestroServiceTest {

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private MaestroMapper maestroMapper;

    @InjectMocks
    private MaestroServiceImpl maestroService;

    private Maestro maestro;
    private MaestroRequest maestroRequest;
    private MaestroResponse maestroResponse;

    @BeforeEach
    void setUp() {

        maestro = Maestro.builder()
                .id(1L)
                .nombre("Juan")
                .apellidoPaterno("Garcia")
                .apellidoMaterno("Lopez")
                .email("juan@correo.com")
                .telefono("4271234567")
                .build();

        maestroRequest = new MaestroRequest(
                "Juan",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");

        maestroResponse = new MaestroResponse(
                1L,
                "Juan Garcia Lopez",
                "juan@correo.com",
                "4271234567",
                List.of());
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraMaestro() {

        // Arrange
        when(maestroRepository.existsByEmailIgnoreCase(
                maestroRequest.email()))
                .thenReturn(false);

        when(maestroRepository.existsByTelefono(
                maestroRequest.telefono()))
                .thenReturn(false);

        when(maestroMapper.requestAEntidad(maestroRequest))
                .thenReturn(maestro);

        when(maestroMapper.entidadAResponse(maestro))
                .thenReturn(maestroResponse);

        // Act
        MaestroResponse resultado =
                maestroService.registrar(maestroRequest);

        // Assert
        assertThat(resultado).isEqualTo(maestroResponse);

        verify(maestroRepository)
                .existsByEmailIgnoreCase(maestroRequest.email());

        verify(maestroRepository)
                .existsByTelefono(maestroRequest.telefono());

        verify(maestroMapper).requestAEntidad(maestroRequest);
        verify(maestroRepository).saveAndFlush(maestro);
        verify(maestroMapper).entidadAResponse(maestro);
    }

    @Test
    void registrar_emailDuplicado_lanzaConflictoException() {

        // Arrange
        when(maestroRepository.existsByEmailIgnoreCase(
                maestroRequest.email()))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> maestroService.registrar(maestroRequest));

        assertThat(excepcion).hasMessage(
                "Ya existe un maestro registrado con el email: "
                        + maestroRequest.email());

        verify(maestroRepository, never()).saveAndFlush(any());
        verifyNoInteractions(maestroMapper);
    }

    @Test
    void registrar_telefonoDuplicado_lanzaConflictoException() {

        // Arrange
        when(maestroRepository.existsByEmailIgnoreCase(
                maestroRequest.email()))
                .thenReturn(false);

        when(maestroRepository.existsByTelefono(
                maestroRequest.telefono()))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> maestroService.registrar(maestroRequest));

        assertThat(excepcion).hasMessage(
                "Ya existe un maestro registrado con el teléfono: "
                        + maestroRequest.telefono());

        verify(maestroRepository, never()).saveAndFlush(any());
        verifyNoInteractions(maestroMapper);
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_maestroExistente_retornaMaestroConCursos() {

        // Arrange
        MaestroResponse response = new MaestroResponse(
                1L,
                "Juan Garcia Lopez",
                "juan@correo.com",
                "4271234567",
                List.of(
                        new DatosCurso(
                                "Programacion Java",
                                "Fundamentos de Java",
                                5),
                        new DatosCurso(
                                "Bases de Datos",
                                "Fundamentos de SQL",
                                6)
                ));

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(maestroMapper.entidadAResponse(maestro))
                .thenReturn(response);

        // Act
        MaestroResponse resultado =
                maestroService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(response);
        assertThat(resultado.cursos()).hasSize(2);

        verify(maestroRepository).findById(1L);
        verify(maestroMapper).entidadAResponse(maestro);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(maestroRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> maestroService.obtenerPorId(99L));

        verify(maestroRepository, never()).saveAndFlush(any());
        verifyNoInteractions(maestroMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conMaestros_retornaLista() {

        // Arrange
        when(maestroRepository.findAll())
                .thenReturn(List.of(maestro));

        when(maestroMapper.entidadAResponse(maestro))
                .thenReturn(maestroResponse);

        // Act
        List<MaestroResponse> resultado =
                maestroService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0)).isEqualTo(maestroResponse);

        verify(maestroRepository).findAll();
        verify(maestroMapper).entidadAResponse(maestro);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(maestroRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> maestroService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(maestroRepository, never()).saveAndFlush(any());
        verifyNoInteractions(maestroMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_mismoEmailYTelefonoPropios_noLanzaConflicto() {

        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Pedro",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");

        MaestroResponse response = new MaestroResponse(
                1L,
                "Pedro Garcia Lopez",
                "juan@correo.com",
                "4271234567",
                List.of());

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot(
                request.email(), 1L))
                .thenReturn(false);

        when(maestroRepository.existsByTelefonoAndIdNot(
                request.telefono(), 1L))
                .thenReturn(false);

        when(maestroMapper.entidadAResponse(maestro))
                .thenReturn(response);

        // Act
        MaestroResponse resultado =
                maestroService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(maestro.getNombre()).isEqualTo("Pedro");
        assertThat(maestro.getEmail()).isEqualTo("juan@correo.com");
        assertThat(maestro.getTelefono()).isEqualTo("4271234567");

        verify(maestroRepository)
                .existsByEmailIgnoreCaseAndIdNot(request.email(), 1L);

        verify(maestroRepository)
                .existsByTelefonoAndIdNot(request.telefono(), 1L);

        verify(maestroRepository).saveAndFlush(maestro);
    }

    @Test
    void actualizar_emailDeOtroMaestro_lanzaConflictoException() {

        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Juan",
                "Garcia",
                "Lopez",
                "pedro@correo.com",
                "4271234567");

        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot(
                request.email(), 1L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> maestroService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "Ya existe un maestro registrado con el email: "
                        + request.email());

        assertThat(maestro.getEmail()).isEqualTo("juan@correo.com");

        verify(maestroRepository, never()).saveAndFlush(any());
        verifyNoInteractions(maestroMapper);
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinGrupos_eliminaMaestro() {

        // Arrange
        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(grupoRepository.existsByMaestroId(1L))
                .thenReturn(false);

        // Act
        maestroService.eliminar(1L);

        // Assert
        verify(grupoRepository).existsByMaestroId(1L);
        verify(maestroRepository).delete(maestro);
        verify(maestroRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {

        // Arrange
        when(maestroRepository.findById(1L))
                .thenReturn(Optional.of(maestro));

        when(grupoRepository.existsByMaestroId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException excepcion = assertThrows(
                EntidadRelacionadaException.class,
                () -> maestroService.eliminar(1L));

        assertThat(excepcion).hasMessage(
                "No se puede eliminar el maestro "
                        + "ya que tiene grupos asignados");

        verify(maestroRepository, never()).delete(any());
        verify(maestroRepository, never()).flush();
        verify(maestroRepository, never()).saveAndFlush(any());
    }
}