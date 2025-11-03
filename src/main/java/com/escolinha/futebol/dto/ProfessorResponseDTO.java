package com.escolinha.futebol.dto;

import com.escolinha.futebol.model.Professor;
import java.time.LocalDate;

public record ProfessorResponseDTO(
        Long id,
        String nome,
        LocalDate dataContratacao
) {
    /**
     * Mapper estático para converter a Entidade Professor para este DTO.
     */
    public static ProfessorResponseDTO fromEntity(Professor professor) {
        return new ProfessorResponseDTO(
                professor.getId(),
                professor.getNome(),
                professor.getDataContratacao()
        );
    }
}