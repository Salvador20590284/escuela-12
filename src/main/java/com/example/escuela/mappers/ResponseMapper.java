package com.example.escuela.mappers;

public interface ResponseMapper<RS, E> {

    RS entidadAResponse(E entidad);

}