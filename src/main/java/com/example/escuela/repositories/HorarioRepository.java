package com.example.escuela.repositories;

import com.example.escuela.entities.Horario;
import com.example.escuela.enums.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    boolean existsByGrupoId(Long idGrupo);

    @Query("""
            SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
            FROM Horario h
            WHERE h.grupo.id = :idGrupo
            AND h.diaSemana = :dia
            AND h.horaInicio < :horaFin
            AND h.horaFin > :horaInicio
            AND (:idHorario IS NULL OR h.id <> :idHorario)
            """)
    boolean existeTraslapePorGrupo(
            @Param("idGrupo") Long idGrupo,
            @Param("dia") DiaSemana dia,
            @Param("horaInicio") String horaInicio,
            @Param("horaFin") String horaFin,
            @Param("idHorario") Long idHorario);

    @Query("""
            SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
            FROM Horario h
            WHERE h.grupo.aula.id = :idAula
            AND h.grupo.periodo = :periodo
            AND h.grupo.id <> :idGrupo
            AND h.diaSemana = :dia
            AND h.horaInicio < :horaFin
            AND h.horaFin > :horaInicio
            AND (:idHorario IS NULL OR h.id <> :idHorario)
            """)
    boolean existeTraslapePorAula(
            @Param("idAula") Long idAula,
            @Param("periodo") String periodo,
            @Param("idGrupo") Long idGrupo,
            @Param("dia") DiaSemana dia,
            @Param("horaInicio") String horaInicio,
            @Param("horaFin") String horaFin,
            @Param("idHorario") Long idHorario);
}