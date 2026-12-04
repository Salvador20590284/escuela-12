package com.example.escuela.Controllers;

import com.example.escuela.controllers.GrupoController;
import com.example.escuela.dto.Grupo.GrupoRequest;
import com.example.escuela.dto.Grupo.GrupoResponse;
import com.example.escuela.dto.datos.DatosAula;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.dto.datos.DatosMaestro;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.grupos.GrupoService;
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

@WebMvcTest(GrupoController.class)
class GrupoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GrupoService grupoService;

    private GrupoRequest grupoRequest;
    private GrupoResponse grupoResponse;

    private DatosCurso datosCurso;
    private DatosMaestro datosMaestro;
    private DatosAula datosAula;

    @BeforeEach
    void setUp() {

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
    void registrar_datosValidos_registraGrupo()
            throws Exception {

        // Arrange
        when(grupoService.registrar(grupoRequest))
                .thenReturn(grupoResponse);

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grupoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.curso.nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.maestro.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.aula.nombre")
                        .value("Aula 101"))
                .andExpect(jsonPath("$.periodo")
                        .value("2026-01"));

        verify(grupoService).registrar(grupoRequest);
    }

    @Test
    void registrar_periodoFormatoValido_registraGrupo()
            throws Exception {

        // Arrange
        when(grupoService.registrar(grupoRequest))
                .thenReturn(grupoResponse);

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grupoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.periodo")
                        .value("2026-01"));

        verify(grupoService).registrar(grupoRequest);
    }

    @Test
    void registrar_combinacionDuplicada_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(grupoService.registrar(grupoRequest))
                .thenThrow(new ConflictoException(
                        "Ya existe un grupo con el mismo curso, "
                                + "maestro, aula y periodo"));

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grupoRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un grupo con el mismo curso, "
                                + "maestro, aula y periodo"));
    }

    @Test
    void registrar_periodoFormatoInvalido_retorna400()
            throws Exception {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                1L, 2L, 3L, "2026-1");

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("periodo: El periodo debe tener el formato "
                                + "yyyy-MM, por ejemplo 2026-01"));

        verify(grupoService, never()).registrar(any());
    }

    @Test
    void registrar_periodoMesInvalido_retorna400()
            throws Exception {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                1L, 2L, 3L, "2026-13");

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("periodo: El periodo debe tener el formato "
                                + "yyyy-MM, por ejemplo 2026-01"));

        verify(grupoService, never()).registrar(any());
    }

    @Test
    void registrar_cursoInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                99L, 2L, 3L, "2026-01");

        when(grupoService.registrar(request))
                .thenThrow(new RecursoNoEncontradoException(
                        "Curso no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Curso no encontrado con id: 99"));
    }

    @Test
    void registrar_bodyVacio_retorna400()
            throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(grupoService, never()).registrar(any());
    }

    @Test
    void registrar_idCursoNulo_retorna400()
            throws Exception {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                null, 2L, 3L, "2026-01");

        // Act + Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("idCurso: El ID del curso es requerido"));

        verify(grupoService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_grupoExistente_retornaGrupoConHorarios()
            throws Exception {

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

        when(grupoService.obtenerPorId(1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(get("/api/grupos/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.horarios.length()").value(2))
                .andExpect(jsonPath("$.horarios[0]")
                        .value("Lunes 08:00 - 10:00"))
                .andExpect(jsonPath("$.horarios[1]")
                        .value("Miercoles 08:00 - 10:00"))
                .andExpect(jsonPath("$.periodo")
                        .value("2026-01"));

        verify(grupoService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(grupoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Grupo no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/grupos/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Grupo no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400()
            throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/api/grupos/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(grupoService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400()
            throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/api/grupos/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(grupoService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conGrupos_retornaLista()
            throws Exception {

        // Arrange
        when(grupoService.listar())
                .thenReturn(List.of(grupoResponse));

        // Act + Assert
        mockMvc.perform(get("/api/grupos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].curso.nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$[0].periodo")
                        .value("2026-01"));

        verify(grupoService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(grupoService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/api/grupos"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaGrupo()
            throws Exception {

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

        when(grupoService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/grupos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.curso.nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.periodo")
                        .value("2026-02"));

        verify(grupoService).actualizar(request, 1L);
    }

    @Test
    void actualizar_combinacionDeOtroGrupo_lanzaConflictoException()
            throws Exception {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                1L, 2L, 3L, "2026-02");

        when(grupoService.actualizar(request, 1L))
                .thenThrow(new ConflictoException(
                        "Ya existe un grupo con el mismo curso, "
                                + "maestro, aula y periodo"));

        // Act + Assert
        mockMvc.perform(put("/api/grupos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un grupo con el mismo curso, "
                                + "maestro, aula y periodo"));
    }

    @Test
    void actualizar_periodoFormatoInvalido_retorna400()
            throws Exception {

        // Arrange
        GrupoRequest request = new GrupoRequest(
                1L, 2L, 3L, "2026-13");

        // Act + Assert
        mockMvc.perform(put("/api/grupos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El periodo debe tener el formato "
                                + "yyyy-MM, por ejemplo 2026-01"));

        verify(grupoService, never()).actualizar(any(), any());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinInscripcionesNiHorarios_eliminaGrupo()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/api/grupos/{id}", id))
                .andExpect(status().isNoContent());

        verify(grupoService).eliminar(id);
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException()
            throws Exception {

        // Arrange
        doThrow(new EntidadRelacionadaException(
                "No se puede eliminar el grupo ya que "
                        + "tiene inscripciones u horarios asignados"))
                .when(grupoService).eliminar(1L);

        // Act + Assert
        mockMvc.perform(delete("/api/grupos/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("No se puede eliminar el grupo ya que "
                                + "tiene inscripciones u horarios asignados"));
    }

    @Test
    void eliminar_conHorarios_lanzaEntidadRelacionadaException()
            throws Exception {

        // Arrange
        doThrow(new EntidadRelacionadaException(
                "No se puede eliminar el grupo ya que "
                        + "tiene inscripciones u horarios asignados"))
                .when(grupoService).eliminar(1L);

        // Act + Assert
        mockMvc.perform(delete("/api/grupos/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("No se puede eliminar el grupo ya que "
                                + "tiene inscripciones u horarios asignados"));
    }
}