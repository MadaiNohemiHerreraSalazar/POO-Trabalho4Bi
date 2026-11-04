package br.edu.ifpr.todolistif.dto;

import java.time.LocalDateTime;

/**
 * DTO DE ENTRADA para informar a conclusao (PATCH /api/todos/{id}/conclusao).
 *
 * Resolve o "desafio dos DTOs": o TodoResponseDTO e so de saida, entao
 * para RECEBER o finishedAt criamos um DTO proprio que tem apenas esse campo.
 * Assim o PATCH so consegue alterar a data de conclusao e mais nada.
 */
public record TodoFinishDTO(LocalDateTime finishedAt) {
}