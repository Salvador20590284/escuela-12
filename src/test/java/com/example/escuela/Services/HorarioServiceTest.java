package com.example.escuela.Services;

import com.example.escuela.dto.Horario.HorarioRequest;
import com.example.escuela.dto.Horario.HorarioResponse;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Horario;
import com.example.escuela.entities.Maestro;
import com.example.escuela.enums.DiaSemana;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.mappers.HorarioMapper;
import com.example.escuela.repositories.GrupoRepository;
import com.example.escuela.repositories.HorarioRepository;
import com.example.escuela.services.horarios.HorarioServiceImpl;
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
class HorarioServiceTest {

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private HorarioMapper horarioMapper;

    @InjectMocks
    private HorarioServiceImpl horarioService;

    private Curso curso;
    private Maestro maestro;
    private Aula aula;
    private Grupo grupo;
    private Grupo grupoOtroPeriodo;
    private Horario horario;

    private HorarioRequest horarioRequest;
    private HorarioResponse horarioResponse;
    private DatosGrupoResumen datosGrupo;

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

        aula = Aula.builder()
                .id(3L)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        grupo = Grupo.builder()
                .id(1L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-01")
                .build();

        grupoOtroPeriodo = Grupo.builder()
                .id(2L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-02")
                .build();

        horario = Horario.builder()
                .id(1L)
                .grupo(grupo)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("08:00")
                .horaFin("10:00")
                .build();

        horarioRequest = new HorarioRequest(
                1L,
                "Lunes",
                "08:00",
                "10:00");

        datosGrupo = new DatosGrupoResumen(
                "Programacion Java",
                "Juan Garcia Lopez",
                "Aula 101",
                "2026-01");

        horarioResponse = new HorarioResponse(
                1L,
                datosGrupo,
                "Lunes 08:00 - 10:00");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraHorario() {

        // Arrange
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioMapper.requestAEntidad(
                horarioRequest, grupo, DiaSemana.LUNES))
                .thenReturn(horario);

        when(horarioRepository.existeTraslapePorGrupo(
                1L, DiaSemana.LUNES,
                "08:00", "10:00", null))
                .thenReturn(false);

        when(horarioRepository.existeTraslapePorAula(
                3L, "2026-01", 1L, DiaSemana.LUNES,
                "08:00", "10:00", null))
                .thenReturn(false);

        when(horarioMapper.entidadAResponse(horario))
                .thenReturn(horarioResponse);

        // Act
        HorarioResponse resultado =
                horarioService.registrar(horarioRequest);

        // Assert
        assertThat(resultado).isEqualTo(horarioResponse);

        verify(horarioRepository).saveAndFlush(horario);
        verify(horarioMapper).entidadAResponse(horario);
    }

    @Test
    void registrar_mismoGrupoDatosIgualesExceptoPeriodo_registraExitosamente() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                2L, "Lunes", "08:00", "10:00");

        Horario nuevoHorario = Horario.create(
                grupoOtroPeriodo,
                DiaSemana.LUNES,
                "08:00",
                "10:00");

        DatosGrupoResumen datosOtroPeriodo =
                new DatosGrupoResumen(
                        "Programacion Java",
                        "Juan Garcia Lopez",
                        "Aula 101",
                        "2026-02");

        HorarioResponse response = new HorarioResponse(
                2L,
                datosOtroPeriodo,
                "Lunes 08:00 - 10:00");

        when(grupoRepository.findById(2L))
                .thenReturn(Optional.of(grupoOtroPeriodo));

        when(horarioMapper.requestAEntidad(
                request, grupoOtroPeriodo, DiaSemana.LUNES))
                .thenReturn(nuevoHorario);

        when(horarioRepository.existeTraslapePorGrupo(
                2L, DiaSemana.LUNES,
                "08:00", "10:00", null))
                .thenReturn(false);

        when(horarioRepository.existeTraslapePorAula(
                3L, "2026-02", 2L, DiaSemana.LUNES,
                "08:00", "10:00", null))
                .thenReturn(false);

        when(horarioMapper.entidadAResponse(nuevoHorario))
                .thenReturn(response);

        // Act
        HorarioResponse resultado =
                horarioService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(response);

        assertThat(nuevoHorario.getGrupo().getPeriodo())
                .isEqualTo("2026-02");

        assertThat(nuevoHorario.getHoraInicio())
                .isEqualTo(horario.getHoraInicio());

        assertThat(nuevoHorario.getHoraFin())
                .isEqualTo(horario.getHoraFin());

        verify(horarioRepository).existeTraslapePorAula(
                3L, "2026-02", 2L, DiaSemana.LUNES,
                "08:00", "10:00", null);

        verify(horarioRepository).saveAndFlush(nuevoHorario);
    }

    @Test
    void registrar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "10:00", "08:00");

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioMapper.requestAEntidad(
                request, grupo, DiaSemana.LUNES))
                .thenAnswer(invocation -> Horario.create(
                        grupo,
                        DiaSemana.LUNES,
                        request.horaInicio(),
                        request.horaFin()));

        // Act + Assert
        DatoInvalidoException excepcion = assertThrows(
                DatoInvalidoException.class,
                () -> horarioService.registrar(request));

        assertThat(excepcion).hasMessage(
                "La hora de finalización debe ser posterior a la de inicio");

        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "08:00", "08:00");

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioMapper.requestAEntidad(
                request, grupo, DiaSemana.LUNES))
                .thenAnswer(invocation -> Horario.create(
                        grupo,
                        DiaSemana.LUNES,
                        request.horaInicio(),
                        request.horaFin()));

        // Act + Assert
        DatoInvalidoException excepcion = assertThrows(
                DatoInvalidoException.class,
                () -> horarioService.registrar(request));

        assertThat(excepcion).hasMessage(
                "La hora de finalización debe ser posterior a la de inicio");

        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {

        // Arrange
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioMapper.requestAEntidad(
                horarioRequest, grupo, DiaSemana.LUNES))
                .thenReturn(horario);

        when(horarioRepository.existeTraslapePorGrupo(
                1L, DiaSemana.LUNES,
                "08:00", "10:00", null))
                .thenReturn(false);

        when(horarioRepository.existeTraslapePorAula(
                3L, "2026-01", 1L, DiaSemana.LUNES,
                "08:00", "10:00", null))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> horarioService.registrar(horarioRequest));

        assertThat(excepcion).hasMessage(
                "El horario se traslapa con otro horario de la misma aula");

        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_traslapeEnElMismoGrupo_lanzaConflictoException() {

        // Arrange
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioMapper.requestAEntidad(
                horarioRequest, grupo, DiaSemana.LUNES))
                .thenReturn(horario);

        when(horarioRepository.existeTraslapePorGrupo(
                1L, DiaSemana.LUNES,
                "08:00", "10:00", null))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> horarioService.registrar(horarioRequest));

        assertThat(excepcion).hasMessage(
                "El horario se traslapa con otro horario del mismo grupo");

        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_grupoInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> horarioService.registrar(horarioRequest));

        verify(horarioRepository, never()).saveAndFlush(any());
        verifyNoInteractions(horarioMapper);
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_horarioExistente_retornaHorario() {

        // Arrange
        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(horarioMapper.entidadAResponse(horario))
                .thenReturn(horarioResponse);

        // Act
        HorarioResponse resultado =
                horarioService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(horarioResponse);

        verify(horarioRepository).findById(1L);
        verify(horarioMapper).entidadAResponse(horario);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(horarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> horarioService.obtenerPorId(99L));

        verify(horarioRepository, never()).saveAndFlush(any());
        verifyNoInteractions(horarioMapper);
    }

    // ---------- listar() ----------

    @Test
    void listar_conHorarios_retornaLista() {

        // Arrange
        when(horarioRepository.findAll())
                .thenReturn(List.of(horario));

        when(horarioMapper.entidadAResponse(horario))
                .thenReturn(horarioResponse);

        // Act
        List<HorarioResponse> resultado =
                horarioService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0)).isEqualTo(horarioResponse);

        verify(horarioRepository).findAll();
        verify(horarioMapper).entidadAResponse(horario);
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {

        // Arrange
        RuntimeException excepcion =
                new RuntimeException("Error de repositorio");

        when(horarioRepository.findAll())
                .thenThrow(excepcion);

        // Act + Assert
        RuntimeException resultado = assertThrows(
                RuntimeException.class,
                () -> horarioService.listar());

        assertThat(resultado).isSameAs(excepcion);

        verify(horarioRepository, never()).saveAndFlush(any());
        verifyNoInteractions(horarioMapper);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaHorario() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "09:00", "11:00");

        HorarioResponse response = new HorarioResponse(
                1L, datosGrupo, "Lunes 09:00 - 11:00");

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioRepository.existeTraslapePorGrupo(
                1L, DiaSemana.LUNES,
                "09:00", "11:00", 1L))
                .thenReturn(false);

        when(horarioRepository.existeTraslapePorAula(
                3L, "2026-01", 1L, DiaSemana.LUNES,
                "09:00", "11:00", 1L))
                .thenReturn(false);

        when(horarioMapper.entidadAResponse(horario))
                .thenReturn(response);

        // Act
        HorarioResponse resultado =
                horarioService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);
        assertThat(horario.getHoraInicio()).isEqualTo("09:00");
        assertThat(horario.getHoraFin()).isEqualTo("11:00");

        verify(horarioRepository).existeTraslapePorGrupo(
                1L, DiaSemana.LUNES,
                "09:00", "11:00", 1L);

        verify(horarioRepository).existeTraslapePorAula(
                3L, "2026-01", 1L, DiaSemana.LUNES,
                "09:00", "11:00", 1L);

        verify(horarioRepository).saveAndFlush(horario);
    }

    @Test
    void actualizar_mismoGrupoDatosIgualesExceptoPeriodo_actualizaExitosamente() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                2L, "Lunes", "08:00", "10:00");

        DatosGrupoResumen datosOtroPeriodo =
                new DatosGrupoResumen(
                        "Programacion Java",
                        "Juan Garcia Lopez",
                        "Aula 101",
                        "2026-02");

        HorarioResponse response = new HorarioResponse(
                1L,
                datosOtroPeriodo,
                "Lunes 08:00 - 10:00");

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(grupoRepository.findById(2L))
                .thenReturn(Optional.of(grupoOtroPeriodo));

        when(horarioRepository.existeTraslapePorGrupo(
                2L, DiaSemana.LUNES,
                "08:00", "10:00", 1L))
                .thenReturn(false);

        when(horarioRepository.existeTraslapePorAula(
                3L, "2026-02", 2L, DiaSemana.LUNES,
                "08:00", "10:00", 1L))
                .thenReturn(false);

        when(horarioMapper.entidadAResponse(horario))
                .thenReturn(response);

        // Act
        HorarioResponse resultado =
                horarioService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(response);
        assertThat(horario.getGrupo()).isSameAs(grupoOtroPeriodo);

        assertThat(horario.getGrupo().getPeriodo())
                .isEqualTo("2026-02");

        assertThat(horario.getHoraInicio()).isEqualTo("08:00");
        assertThat(horario.getHoraFin()).isEqualTo("10:00");

        verify(horarioRepository).existeTraslapePorAula(
                3L, "2026-02", 2L, DiaSemana.LUNES,
                "08:00", "10:00", 1L);

        verify(horarioRepository).saveAndFlush(horario);
    }

    @Test
    void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "10:00", "08:00");

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        // Act + Assert
        DatoInvalidoException excepcion = assertThrows(
                DatoInvalidoException.class,
                () -> horarioService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "La hora de finalización debe ser posterior a la de inicio");

        assertThat(horario.getHoraInicio()).isEqualTo("08:00");
        assertThat(horario.getHoraFin()).isEqualTo("10:00");

        verify(horarioRepository, never()).saveAndFlush(any());
        verifyNoInteractions(horarioMapper);
    }

    @Test
    void actualizar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "08:00", "08:00");

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        // Act + Assert
        DatoInvalidoException excepcion = assertThrows(
                DatoInvalidoException.class,
                () -> horarioService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "La hora de finalización debe ser posterior a la de inicio");

        verify(horarioRepository, never()).saveAndFlush(any());
        verifyNoInteractions(horarioMapper);
    }

    @Test
    void actualizar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "09:00", "11:00");

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioRepository.existeTraslapePorGrupo(
                1L, DiaSemana.LUNES,
                "09:00", "11:00", 1L))
                .thenReturn(false);

        when(horarioRepository.existeTraslapePorAula(
                3L, "2026-01", 1L, DiaSemana.LUNES,
                "09:00", "11:00", 1L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> horarioService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "El horario se traslapa con otro horario de la misma aula");

        assertThat(horario.getHoraInicio()).isEqualTo("08:00");
        assertThat(horario.getHoraFin()).isEqualTo("10:00");

        verify(horarioRepository, never()).saveAndFlush(any());
        verifyNoInteractions(horarioMapper);
    }

    @Test
    void actualizar_traslapeEnElMismoGrupo_lanzaConflictoException() {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "09:00", "11:00");

        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(horarioRepository.existeTraslapePorGrupo(
                1L, DiaSemana.LUNES,
                "09:00", "11:00", 1L))
                .thenReturn(true);

        // Act + Assert
        ConflictoException excepcion = assertThrows(
                ConflictoException.class,
                () -> horarioService.actualizar(request, 1L));

        assertThat(excepcion).hasMessage(
                "El horario se traslapa con otro horario del mismo grupo");

        verify(horarioRepository, never()).saveAndFlush(any());
        verifyNoInteractions(horarioMapper);
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_horarioExistente_eliminaHorario() {

        // Arrange
        when(horarioRepository.findById(1L))
                .thenReturn(Optional.of(horario));

        // Act
        horarioService.eliminar(1L);

        // Assert
        verify(horarioRepository).delete(horario);
        verify(horarioRepository).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {

        // Arrange
        when(horarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> horarioService.eliminar(99L));

        verify(horarioRepository, never()).delete(any());
        verify(horarioRepository, never()).flush();
        verify(horarioRepository, never()).saveAndFlush(any());
    }
}