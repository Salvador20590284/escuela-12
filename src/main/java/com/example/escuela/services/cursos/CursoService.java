package com.example.escuela.services.cursos;

import com.example.escuela.dto.Curso.CursoRequest;
import com.example.escuela.dto.Curso.CursoResponse;
import com.example.escuela.services.CrudService;

import java.util.List;

public interface CursoService extends CrudService<CursoRequest, CursoResponse> {
    @Override
    default List<CursoResponse> listar() {
        return List.of();
    }

    @Override
    default CursoResponse obtenerPorId(Long id) {
        return null;
    }

    @Override
    default CursoResponse registrar(CursoRequest request) {
        return null;
    }

    @Override
    default CursoResponse actualizar(CursoRequest request, Long id) {
        return null;
    }

    @Override
    default void eliminar(Long id) {

    }
}