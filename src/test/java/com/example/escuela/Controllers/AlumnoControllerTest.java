package com.example.escuela.Controllers;

import com.example.escuela.controllers.AlumnoController;
import com.example.escuela.dto.Alumno.AlumnoRequest;
import com.example.escuela.dto.Alumno.AlumnoResponse;
import com.example.escuela.dto.datos.DatosCalificacion;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.alumnos.AlumnoServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlumnoController.class)
class AlumnoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AlumnoServices alumnoService;

    private AlumnoResponse alumnoResponse;

    @BeforeEach
    void setUp() {

        alumnoResponse = new AlumnoResponse(
                1L,
                "Juan Garcia Lopez",
                "juan.garcia@alumnos.com",
                "A202600001",
                "15/01/2026",
                List.of(),
                new BigDecimal("0.00"));
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_generaMatriculaYEmail()
            throws Exception {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Juan", "Garcia", "Lopez");

        when(alumnoService.registrar(request))
                .thenReturn(alumnoResponse);

        // Act + Assert
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("juan.garcia@alumnos.com"))
                .andExpect(jsonPath("$.matricula")
                        .value("A202600001"));

        verify(alumnoService).registrar(request);
    }

    @Test
    void registrar_nombreVacio_lanzaDatoInvalidoException()
            throws Exception {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "", "Garcia", "Lopez");

        // Act + Assert
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("nombre: El nombre del alumno es requerido"));

        verify(alumnoService, never()).registrar(any());
    }

    @Test
    void registrar_bodyVacio_retorna400() throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(alumnoService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_alumnoExistente_retornaAlumnoConPromedio()
            throws Exception {

        // Arrange
        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Juan Garcia Lopez",
                "juan.garcia@alumnos.com",
                "A202600001",
                "15/01/2026",
                List.of(
                        new DatosCalificacion(
                                "Programacion Java",
                                "2026-01",
                                new BigDecimal("8.0")),
                        new DatosCalificacion(
                                "Bases de Datos",
                                "2026-01",
                                new BigDecimal("10.0"))
                ),
                new BigDecimal("9.00"));

        when(alumnoService.obtenerPorId(1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(get("/api/alumnos/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.calificaciones.length()")
                        .value(2))
                .andExpect(jsonPath("$.promedio").value(9.00));
    }

    @Test
    void obtenerPorId_sinCalificaciones_retornaPromedioCero()
            throws Exception {

        // Arrange
        when(alumnoService.obtenerPorId(1L))
                .thenReturn(alumnoResponse);

        // Act + Assert
        mockMvc.perform(get("/api/alumnos/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificaciones").isEmpty())
                .andExpect(jsonPath("$.promedio").value(0.00));
    }

    @Test
    void obtenerPorId_conCalificacionesNulas_ignoraNulosEnPromedio()
            throws Exception {

        // Arrange
        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Juan Garcia Lopez",
                "juan.garcia@alumnos.com",
                "A202600001",
                "15/01/2026",
                List.of(
                        new DatosCalificacion(
                                "Programacion Java",
                                "2026-01",
                                new BigDecimal("8.0")),
                        new DatosCalificacion(
                                "Bases de Datos",
                                "2026-01",
                                new BigDecimal("10.0")),
                        new DatosCalificacion(
                                "Redes",
                                "2026-01",
                                null)
                ),
                new BigDecimal("9.00"));

        when(alumnoService.obtenerPorId(1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(get("/api/alumnos/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificaciones.length()")
                        .value(3))
                .andExpect(jsonPath("$.calificaciones[2].calificacion")
                        .doesNotExist())
                .andExpect(jsonPath("$.promedio").value(9.00));
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(alumnoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Alumno no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/alumnos/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Alumno no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400() throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/api/alumnos/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(alumnoService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400() throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/api/alumnos/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(alumnoService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conAlumnos_retornaLista() throws Exception {

        // Arrange
        when(alumnoService.listar())
                .thenReturn(List.of(alumnoResponse));

        // Act + Assert
        mockMvc.perform(get("/api/alumnos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre")
                        .value("Juan Garcia Lopez"));

        verify(alumnoService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(alumnoService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/api/alumnos"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    @Test
    void listar_errorInterno_retorna500() throws Exception {

        // Arrange
        when(alumnoService.listar())
                .thenThrow(new RuntimeException("Error interno"));

        // Act + Assert
        mockMvc.perform(get("/api/alumnos"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_cambiaNombre_regeneraMatriculaYEmail()
            throws Exception {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Pedro", "Garcia", "Lopez");

        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Pedro Garcia Lopez",
                "pedro.garcia@alumnos.com",
                "A202600002",
                "15/01/2026",
                List.of(),
                new BigDecimal("0.00"));

        when(alumnoService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/alumnos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Pedro Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("pedro.garcia@alumnos.com"))
                .andExpect(jsonPath("$.matricula")
                        .value("A202600002"));

        verify(alumnoService).actualizar(request, 1L);
    }

    @Test
    void actualizar_cambiaSoloApellidoMaterno_regeneraMatriculaYEmail()
            throws Exception {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Juan", "Garcia", "Ramirez");

        AlumnoResponse response = new AlumnoResponse(
                1L,
                "Juan Garcia Ramirez",
                "juan.ramirez@alumnos.com",
                "A202600003",
                "15/01/2026",
                List.of(),
                new BigDecimal("0.00"));

        when(alumnoService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/alumnos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Ramirez"))
                .andExpect(jsonPath("$.email")
                        .value("juan.ramirez@alumnos.com"))
                .andExpect(jsonPath("$.matricula")
                        .value("A202600003"));

        verify(alumnoService).actualizar(request, 1L);
    }

    @Test
    void actualizar_sinCambiosEnDatos_noRegeneraNiGuarda()
            throws Exception {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Juan", "Garcia", "Lopez");

        when(alumnoService.actualizar(request, 1L))
                .thenReturn(alumnoResponse);

        // Act + Assert
        mockMvc.perform(put("/api/alumnos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.email")
                        .value("juan.garcia@alumnos.com"))
                .andExpect(jsonPath("$.matricula")
                        .value("A202600001"));

        verify(alumnoService).actualizar(request, 1L);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        AlumnoRequest request = new AlumnoRequest(
                "Pedro", "Garcia", "Lopez");

        when(alumnoService.actualizar(request, 99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Alumno no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(put("/api/alumnos/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Alumno no encontrado con id: 99"));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinInscripciones_eliminaAlumno()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/api/alumnos/{id}", id))
                .andExpect(status().isNoContent());

        verify(alumnoService).eliminar(id);
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException()
            throws Exception {

        // Arrange
        org.mockito.Mockito.doThrow(
                        new EntidadRelacionadaException(
                                "No se puede eliminar el alumno ya que " +
                                        "tiene inscripciones asignadas"))
                .when(alumnoService).eliminar(1L);

        // Act + Assert
        mockMvc.perform(delete("/api/alumnos/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("No se puede eliminar el alumno ya que " +
                                "tiene inscripciones asignadas"));
    }
}