package com.example.escuela.Controllers;

import com.example.escuela.controllers.MaestroController;
import com.example.escuela.dto.Maestro.MaestroRequest;
import com.example.escuela.dto.Maestro.MaestroResponse;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.maestros.MaestroService;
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

@WebMvcTest(MaestroController.class)
class MaestroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MaestroService maestroService;

    private MaestroRequest maestroRequest;
    private MaestroResponse maestroResponse;

    @BeforeEach
    void setUp() {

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
    void registrar_datosValidos_registraMaestro()
            throws Exception {

        // Arrange
        when(maestroService.registrar(maestroRequest))
                .thenReturn(maestroResponse);

        // Act + Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(maestroRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("juan@correo.com"))
                .andExpect(jsonPath("$.telefono")
                        .value("4271234567"));

        verify(maestroService).registrar(maestroRequest);
    }

    @Test
    void registrar_emailDuplicado_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(maestroService.registrar(maestroRequest))
                .thenThrow(new ConflictoException(
                        "Ya existe un maestro registrado con el email: "
                                + maestroRequest.email()));

        // Act + Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(maestroRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un maestro registrado con el email: "
                                + maestroRequest.email()));
    }

    @Test
    void registrar_telefonoDuplicado_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(maestroService.registrar(maestroRequest))
                .thenThrow(new ConflictoException(
                        "Ya existe un maestro registrado con el teléfono: "
                                + maestroRequest.telefono()));

        // Act + Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(maestroRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un maestro registrado con el teléfono: "
                                + maestroRequest.telefono()));
    }

    @Test
    void registrar_bodyVacio_retorna400() throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(maestroService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_maestroExistente_retornaMaestroConCursos()
            throws Exception {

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

        when(maestroService.obtenerPorId(1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(get("/api/maestros/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.cursos.length()").value(2))
                .andExpect(jsonPath("$.cursos[0].nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.cursos[1].nombre")
                        .value("Bases de Datos"));

        verify(maestroService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(maestroService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Maestro no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/maestros/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Maestro no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400() throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/api/maestros/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(maestroService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400() throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/api/maestros/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(maestroService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conMaestros_retornaLista() throws Exception {

        // Arrange
        when(maestroService.listar())
                .thenReturn(List.of(maestroResponse));

        // Act + Assert
        mockMvc.perform(get("/api/maestros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre")
                        .value("Juan Garcia Lopez"));

        verify(maestroService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(maestroService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/api/maestros"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    @Test
    void listar_errorInterno_retorna500() throws Exception {

        // Arrange
        when(maestroService.listar())
                .thenThrow(new RuntimeException("Error interno"));

        // Act + Assert
        mockMvc.perform(get("/api/maestros"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_mismoEmailYTelefonoPropios_noLanzaConflicto()
            throws Exception {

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

        when(maestroService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/maestros/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Pedro Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("juan@correo.com"))
                .andExpect(jsonPath("$.telefono")
                        .value("4271234567"));

        verify(maestroService).actualizar(request, 1L);
    }

    @Test
    void actualizar_emailDeOtroMaestro_lanzaConflictoException()
            throws Exception {

        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Juan",
                "Garcia",
                "Lopez",
                "pedro@correo.com",
                "4271234567");

        when(maestroService.actualizar(request, 1L))
                .thenThrow(new ConflictoException(
                        "Ya existe un maestro registrado con el email: "
                                + request.email()));

        // Act + Assert
        mockMvc.perform(put("/api/maestros/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un maestro registrado con el email: "
                                + request.email()));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinGrupos_eliminaMaestro()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/api/maestros/{id}", id))
                .andExpect(status().isNoContent());

        verify(maestroService).eliminar(id);
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException()
            throws Exception {

        // Arrange
        doThrow(new EntidadRelacionadaException(
                "No se puede eliminar el maestro "
                        + "ya que tiene grupos asignados"))
                .when(maestroService).eliminar(1L);

        // Act + Assert
        mockMvc.perform(delete("/api/maestros/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("No se puede eliminar el maestro "
                                + "ya que tiene grupos asignados"));
    }
}