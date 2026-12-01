package com.example.escuela.mappers;

public interface CommonMapper<RQ, RS, E>
        extends ResponseMapper<RS, E> {

    E requestAEntidad(RQ request);

}