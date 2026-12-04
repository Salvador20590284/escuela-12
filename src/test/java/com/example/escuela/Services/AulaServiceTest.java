package com.example.escuela.Services;

import com.example.escuela.dto.Aula.AulaRequest;
import com.example.escuela.dto.Aula.AulaResponse;
import com.example.escuela.entities.Aula;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.AulaMapper;
import com.example.escuela.repositories.AulaRepository;
import com.example.escuela.repositories.GrupoRepository;
import com.example.escuela.services.aulas.AulaServiceImpl;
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
class AulaServiceTest {

    @Mock
    private AulaRepository aulaRepository;

    @Mock
    private AulaMapper aulaMapper;

    @Mock
    private GrupoRepository grupoRepository;

    @InjectMocks
    private AulaServiceImpl aulaService;

    private Aula aula;
    private AulaRequest aulaRequest;
    private AulaResponse aulaResponse;

    @BeforeEach
    void setUp() {

        aula = Aula.builder()
                .id(1L)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        aulaRequest = new AulaRequest(
                "Aula 101", 30);

        aulaResponse = new AulaResponse(
                1L, "Aula 101", 30);
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraAula() {

        // Arrange
        when(aulaRepository.existsByNombreIgnoreCase(
                aulaRequest.nombre()))
                .thenReturn(false);

        when(aulaMapper.requestAEntidad(aulaRequest))
                .thenReturn(aula);

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(aulaResponse);

        // Act
        AulaResponse resultado =
                aulaService.registrar(aulaRequest);

        // Assert
        assertThat(resultado).isEqualTo(aulaResponse);

        verify(aulaRepository)
                .existsByNombreIgnoreCase("Aula 101");

        verify(aulaMapper).requestAEntidad(aulaRequest);
        verify(aulaRepository).saveAndFlush(aula);
        verify(aulaMapper).entidadAResponse(aula);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {

        // Arrange
        when(aulaRepository.existsByNombreIgnoreCase(
                aulaRequest.nombre()))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> aulaService.registrar(aulaRequest));

        assertThat(excepcion).hasMessage(
                "Ya existe un aula con el nombre: Aula 101");

        verify(aulaRepository, never()).saveAndFlush(any());
        verifyNoInteractions(aulaMapper);
    }

    @Test
    void registrar_nombreConEspacios_normalizaNombre() {

        // Arrange
        AulaRequest request = new AulaRequest(
                " Aula 101 ", 30);

        when(aulaRepository.existsByNombreIgnoreCase(
                "Aula 101"))
                .thenReturn(false);

        when(aulaMapper.requestAEntidad(aulaRequest))
                .thenReturn(aula);

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(aulaResponse);

        // Act
        AulaResponse resultado =
                aulaService.registrar(request);

        // Assert
        assertThat(resultado.nombre()).isEqualTo("Aula 101");

        verify(aulaRepository)
                .existsByNombreIgnoreCase("Aula 101");

        verify(aulaMapper).requestAEntidad(aulaRequest);
        verify(aulaRepository).saveAndFlush(aula);
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_aulaExistente_retornaAula() {

        // Arrange
        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(aulaResponse);

        // Act
        AulaResponse resultado =
                aulaService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(aulaResponse);
        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.nombre()).isEqualTo("Aula 101");
        assertThat(resultado.capacidad()).isEqualTo(30);

        verify(aulaRepository).findById(1L);
        verify(aulaMapper).entidadAResponse(aula);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(aulaRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> aulaService.obtenerPorId(99L));

        verify(aulaRepository, never()).saveAndFlush(any());
        verifyNoInteractions(aulaMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conAulas_retornaLista() {

        // Arrange
        when(aulaRepository.findAll())
                .thenReturn(List.of(aula));

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(aulaResponse);

        // Act
        List<AulaResponse> resultado =
                aulaService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0)).isEqualTo(aulaResponse);

        verify(aulaRepository).findAll();
        verify(aulaMapper).entidadAResponse(aula);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(aulaRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> aulaService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(aulaRepository, never()).saveAndFlush(any());
        verifyNoInteractions(aulaMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaAula() {

        // Arrange
        AulaRequest request = new AulaRequest(
                "Aula 102", 40);

        AulaResponse response = new AulaResponse(
                1L, "Aula 102", 40);

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L))
                .thenReturn(false);

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(response);

        // Act
        AulaResponse resultado =
                aulaService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);
        assertThat(aula.getNombre()).isEqualTo("Aula 102");
        assertThat(aula.getCapacidad()).isEqualTo(40);

        verify(aulaRepository)
                .existsByNombreIgnoreCaseAndIdNot("Aula 102", 1L);

        verify(aulaRepository).saveAndFlush(aula);
    }

    @Test
    void actualizar_mismoNombrePropio_noLanzaConflicto() {

        // Arrange
        AulaRequest request = new AulaRequest(
                "Aula 101", 50);

        AulaResponse response = new AulaResponse(
                1L, "Aula 101", 50);

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L))
                .thenReturn(false);

        when(aulaMapper.entidadAResponse(aula))
                .thenReturn(response);

        // Act
        AulaResponse resultado =
                aulaService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);
        assertThat(aula.getNombre()).isEqualTo("Aula 101");
        assertThat(aula.getCapacidad()).isEqualTo(50);

        verify(aulaRepository)
                .existsByNombreIgnoreCaseAndIdNot("Aula 101", 1L);

        verify(aulaRepository).saveAndFlush(aula);
    }

    @Test
    void actualizar_nombreDeOtraAula_lanzaConflictoException() {

        // Arrange
        AulaRequest request = new AulaRequest(
                "Aula 102", 40);

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> aulaService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "Ya existe un aula con el nombre: Aula 102");

        assertThat(aula.getNombre()).isEqualTo("Aula 101");
        assertThat(aula.getCapacidad()).isEqualTo(30);

        verify(aulaRepository, never()).saveAndFlush(any());
        verifyNoInteractions(aulaMapper);
    }

    @Test
    void actualizar_capacidadInvalida_lanzaDatoInvalidoException() {

        // Arrange
        AulaRequest request = new AulaRequest(
                "Aula 101", 0);

        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), 1L))
                .thenReturn(false);

        // Act + Assert
        DatoInvalidoException excepcion = assertThrows(
                DatoInvalidoException.class,
                () -> aulaService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "La capacidad debe encontrarse entre 1 y 9999");

        assertThat(aula.getCapacidad()).isEqualTo(30);

        verify(aulaRepository, never()).saveAndFlush(any());
        verifyNoInteractions(aulaMapper);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(aulaRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> aulaService.actualizar(aulaRequest, 99L));

        verify(aulaRepository, never()).saveAndFlush(any());
        verifyNoInteractions(aulaMapper);
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinGrupos_eliminaAula() {

        // Arrange
        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository.existsByAulaId(1L))
                .thenReturn(false);

        // Act
        aulaService.eliminar(1L);

        // Assert
        verify(grupoRepository).existsByAulaId(1L);
        verify(aulaRepository).delete(aula);
        verify(aulaRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {

        // Arrange
        when(aulaRepository.findById(1L))
                .thenReturn(Optional.of(aula));

        when(grupoRepository.existsByAulaId(1L))
                .thenReturn(true);

        // Act + Assert
        EntidadRelacionadaException excepcion = assertThrows(
                EntidadRelacionadaException.class,
                () -> aulaService.eliminar(1L));

        assertThat(excepcion).hasMessage(
                "No se puede eliminar el aula ya que "
                        + "tiene grupos asignados");

        verify(aulaRepository, never()).delete(any());
        verify(aulaRepository, never()).flush();
        verify(aulaRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(aulaRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> aulaService.eliminar(99L));

        verify(aulaRepository, never()).delete(any());
        verify(aulaRepository, never()).flush();
        verifyNoInteractions(grupoRepository);
    }
}