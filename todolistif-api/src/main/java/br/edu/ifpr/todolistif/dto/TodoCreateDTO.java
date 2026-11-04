package br.edu.ifpr.todolistif.dto;

import java.time.LocalDateTime;

/**
 * DTO DE ENTRADA para o cadastro (POST /api/todos).
 *
 * Contem SOMENTE o que o cliente pode enviar: titulo e prazo.
 * "record" é uma classe imutável com construtor e getters automáticos.
 */
public record TodoCreateDTO(String title, LocalDateTime deadLine) {
}