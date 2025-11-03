package com.escolinha.futebol.controller;

import com.escolinha.futebol.dto.MatriculaRequestDTO;
import com.escolinha.futebol.dto.MatriculaResponseDTO;
import com.escolinha.futebol.model.Matricula;
import com.escolinha.futebol.service.MatriculaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/matriculas")
@RequiredArgsConstructor
public class MatriculaController {

    private final MatriculaService matriculaService;

    /**
     * Endpoint: POST /api/matriculas
     * Realiza uma nova matrícula (a principal regra de negócio).
     */
    @PostMapping
    public ResponseEntity<MatriculaResponseDTO> realizarMatricula(@RequestBody @Valid MatriculaRequestDTO requestDTO) {

        // 1. Chama o Service com os IDs do DTO
        // O Service fará TODAS as validações (vagas, idade, duplicidade, etc.)
        Matricula novaMatricula = matriculaService.realizarMatricula(
                requestDTO.alunoId(),
                requestDTO.turmaId()
        );

        // 2. Converte a Entidade salva para o DTO de Resposta
        MatriculaResponseDTO respostaDTO = MatriculaResponseDTO.fromEntity(novaMatricula);

        // 3. Retorna HTTP 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(respostaDTO);
    }

    /**
     * Endpoint: GET /api/matriculas
     * Lista matrículas, podendo filtrar por aluno ou turma.
     * Ex: GET /api/matriculas?alunoId=1
     * Ex: GET /api/matriculas?turmaId=2
     */
    @GetMapping
    public ResponseEntity<List<MatriculaResponseDTO>> listarMatriculas(
            @RequestParam(required = false) Long alunoId,
            @RequestParam(required = false) Long turmaId
    ) {
        List<Matricula> matriculas;

        if (alunoId != null) {
            matriculas = matriculaService.listarPorAluno(alunoId);
        } else if (turmaId != null) {
            matriculas = matriculaService.listarPorTurma(turmaId);
        } else {
            matriculas = matriculaService.listarTodas();
        }

        // Converte a lista de Entidades para lista de DTOs
        List<MatriculaResponseDTO> respostaDTOs = matriculas.stream()
                .map(MatriculaResponseDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(respostaDTOs);
    }

    /**
     * Endpoint: PUT /api/matriculas/{id}/trancar
     * Altera o status de uma matrícula para TRANCADA.
     */
    @PutMapping("/{id}/trancar")
    public ResponseEntity<MatriculaResponseDTO> trancarMatricula(@PathVariable Long id) {
        Matricula matriculaTrancada = matriculaService.trancarMatricula(id);

        return ResponseEntity.ok(MatriculaResponseDTO.fromEntity(matriculaTrancada));
    }

    // (Poderíamos adicionar endpoints similares para /cancelar ou /ativar)
}