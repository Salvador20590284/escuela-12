package com.example.escuela.Controllers;

import com.example.escuela.controllers.HorarioController;
import com.example.escuela.dto.Horario.HorarioRequest;
import com.example.escuela.dto.Horario.HorarioResponse;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.horarios.HorarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HorarioController.class)
class HorarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private HorarioService horarioService;

    private HorarioRequest horarioRequest;
    private HorarioResponse horarioResponse;
    private DatosGrupoResumen datosGrupo;

    @BeforeEach
    void setUp() {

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
    void registrar_datosValidos_registraHorario()
            throws Exception {

        // Arrange
        when(horarioService.registrar(horarioRequest))
                .thenReturn(horarioResponse);

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(horarioRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.grupo.curso")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.grupo.maestro")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.grupo.aula")
                        .value("Aula 101"))
                .andExpect(jsonPath("$.grupo.periodo")
                        .value("2026-01"))
                .andExpect(jsonPath("$.horario")
                        .value("Lunes 08:00 - 10:00"));

        verify(horarioService).registrar(horarioRequest);
    }

    @Test
    void registrar_mismoGrupoDatosIgualesExceptoPeriodo_registraExitosamente()
            throws Exception {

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
                2L,
                datosOtroPeriodo,
                "Lunes 08:00 - 10:00");

        when(horarioService.registrar(request))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.grupo.periodo")
                        .value("2026-02"))
                .andExpect(jsonPath("$.horario")
                        .value("Lunes 08:00 - 10:00"));

        verify(horarioService).registrar(request);
    }

    @Test
    void registrar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "10:00", "08:00");

        when(horarioService.registrar(request))
                .thenThrow(new DatoInvalidoException(
                        "La hora de finalización debe ser posterior a la de inicio"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("La hora de finalización debe ser posterior a la de inicio"));
    }

    @Test
    void registrar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "08:00", "08:00");

        when(horarioService.registrar(request))
                .thenThrow(new DatoInvalidoException(
                        "La hora de finalización debe ser posterior a la de inicio"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("La hora de finalización debe ser posterior a la de inicio"));
    }

    @Test
    void registrar_aulaOcupadaPorOtroGrupo_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(horarioService.registrar(horarioRequest))
                .thenThrow(new ConflictoException(
                        "El horario se traslapa con otro horario de la misma aula"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(horarioRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("El horario se traslapa con otro horario de la misma aula"));
    }

    @Test
    void registrar_traslapeEnElMismoGrupo_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(horarioService.registrar(horarioRequest))
                .thenThrow(new ConflictoException(
                        "El horario se traslapa con otro horario del mismo grupo"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(horarioRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("El horario se traslapa con otro horario del mismo grupo"));
    }

    @Test
    void registrar_formatoHoraInvalido_retorna400()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "8:00", "10:00");

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("horaInicio: La hora de inicio debe tener el formato HH:mm"));

        verify(horarioService, never()).registrar(any());
    }

    @Test
    void registrar_horaFueraDeRango_retorna400()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "08:00", "25:00");

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("horaFin: La hora de finalización debe tener el formato HH:mm"));

        verify(horarioService, never()).registrar(any());
    }

    @Test
    void registrar_grupoInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                99L, "Lunes", "08:00", "10:00");

        when(horarioService.registrar(request))
                .thenThrow(new RecursoNoEncontradoException(
                        "Grupo no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Grupo no encontrado con id: 99"));
    }

    @Test
    void registrar_bodyVacio_retorna400()
            throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(horarioService, never()).registrar(any());
    }

    @Test
    void registrar_idGrupoNulo_retorna400()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                null, "Lunes", "08:00", "10:00");

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("idGrupo: El ID del grupo es requerido"));

        verify(horarioService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_horarioExistente_retornaHorario()
            throws Exception {

        // Arrange
        when(horarioService.obtenerPorId(1L))
                .thenReturn(horarioResponse);

        // Act + Assert
        mockMvc.perform(get("/api/horarios/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.grupo.periodo")
                        .value("2026-01"))
                .andExpect(jsonPath("$.horario")
                        .value("Lunes 08:00 - 10:00"));

        verify(horarioService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(horarioService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Horario no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/horarios/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Horario no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400()
            throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/api/horarios/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(horarioService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400()
            throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/api/horarios/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(horarioService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conHorarios_retornaLista()
            throws Exception {

        // Arrange
        when(horarioService.listar())
                .thenReturn(List.of(horarioResponse));

        // Act + Assert
        mockMvc.perform(get("/api/horarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].horario")
                        .value("Lunes 08:00 - 10:00"));

        verify(horarioService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(horarioService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/api/horarios"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaHorario()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "09:00", "11:00");

        HorarioResponse response = new HorarioResponse(
                1L,
                datosGrupo,
                "Lunes 09:00 - 11:00");

        when(horarioService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.horario")
                        .value("Lunes 09:00 - 11:00"));

        verify(horarioService).actualizar(request, 1L);
    }

    @Test
    void actualizar_mismoGrupoDatosIgualesExceptoPeriodo_actualizaExitosamente()
            throws Exception {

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

        when(horarioService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.periodo")
                        .value("2026-02"))
                .andExpect(jsonPath("$.horario")
                        .value("Lunes 08:00 - 10:00"));

        verify(horarioService).actualizar(request, 1L);
    }

    @Test
    void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "10:00", "08:00");

        when(horarioService.actualizar(request, 1L))
                .thenThrow(new DatoInvalidoException(
                        "La hora de finalización debe ser posterior a la de inicio"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("La hora de finalización debe ser posterior a la de inicio"));
    }

    @Test
    void actualizar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "08:00", "08:00");

        when(horarioService.actualizar(request, 1L))
                .thenThrow(new DatoInvalidoException(
                        "La hora de finalización debe ser posterior a la de inicio"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("La hora de finalización debe ser posterior a la de inicio"));
    }

    @Test
    void actualizar_aulaOcupadaPorOtroGrupo_lanzaConflictoException()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "09:00", "11:00");

        when(horarioService.actualizar(request, 1L))
                .thenThrow(new ConflictoException(
                        "El horario se traslapa con otro horario de la misma aula"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("El horario se traslapa con otro horario de la misma aula"));
    }

    @Test
    void actualizar_traslapeEnElMismoGrupo_lanzaConflictoException()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "09:00", "11:00");

        when(horarioService.actualizar(request, 1L))
                .thenThrow(new ConflictoException(
                        "El horario se traslapa con otro horario del mismo grupo"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("El horario se traslapa con otro horario del mismo grupo"));
    }

    @Test
    void actualizar_formatoHoraInvalido_retorna400()
            throws Exception {

        // Arrange
        HorarioRequest request = new HorarioRequest(
                1L, "Lunes", "8:00", "10:00");

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("La hora de inicio debe tener el formato HH:mm"));

        verify(horarioService, never()).actualizar(any(), any());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_horarioExistente_eliminaHorario()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/api/horarios/{id}", id))
                .andExpect(status().isNoContent());

        verify(horarioService).eliminar(id);
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        doThrow(new RecursoNoEncontradoException(
                "Horario no encontrado con id: 99"))
                .when(horarioService).eliminar(99L);

        // Act + Assert
        mockMvc.perform(delete("/api/horarios/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Horario no encontrado con id: 99"));
    }
}