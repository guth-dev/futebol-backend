package com.escolinha.futebol.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalTime;

public record TurmaRequestDTO(
        @NotBlank(message = "O nome da turma é obrigatório.")
        String nome,

        @Positive(message = "Faixa etária deve ser positiva.")
        Integer faixaEtariaMinima,

        @Positive(message = "Faixa etária deve ser positiva.")
        Integer faixaEtariaMaxima,

        String diaSemana, // Ex: "Segunda/Quarta"
        LocalTime horarioInicio,
        LocalTime horarioFim,

        @Positive(message = "Limite de alunos deve ser positivo.")
        Integer limiteAlunos,

        @NotNull(message = "O ID do professor é obrigatório.")
        Long professorId // A chave para a associação
) {
}