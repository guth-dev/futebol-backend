package com.escolinha.futebol.dto;

import com.escolinha.futebol.model.Turma;

import java.time.LocalTime;

public record TurmaResponseDTO(
        Long id,
        String nome,
        Integer faixaEtariaMinima,
        Integer faixaEtariaMaxima,
        String diaSemana,
        LocalTime horarioInicio,
        LocalTime horarioFim,
        Integer limiteAlunos,
        ProfessorMinDTO professor // Objeto aninhado com ID e Nome
) {
    /**
     * Mapper estático para converter a Entidade Turma para este DTO.
     */
    public static TurmaResponseDTO fromEntity(Turma turma) {
        return new TurmaResponseDTO(
                turma.getId(),
                turma.getNome(),
                turma.getFaixaEtariaMinima(),
                turma.getFaixaEtariaMaxima(),
                turma.getDiaSemana(),
                turma.getHorarioInicio(),
                turma.getHorarioFim(),
                turma.getLimiteAlunos(),
                ProfessorMinDTO.fromEntity(turma.getProfessor()) // Converte o professor
        );
    }
}