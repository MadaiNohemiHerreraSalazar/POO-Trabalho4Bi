package br.edu.ifpr.todolistif.dto;

import java.time.LocalDateTime;

import br.edu.ifpr.todolistif.model.Todo;

/**
 * DTO DE SAÍDA: é o formato que a API devolve ao cliente em JSON.
 *
 * Todos os atributos são "final" e só têm getter: a resposta é imutável.
 * O Jackson usa os getters para montar o JSON.
 */
public class TodoResponseDTO {
    private final Long id;
    private final String title;
    private final LocalDateTime createdAt;
    private final LocalDateTime deadLine;
    private final LocalDateTime finishedAt; // habilitado: data de conclusão

    // Converte a entidade Todo (banco) neste DTO (resposta da API).
    public TodoResponseDTO(Todo todo) {
        this.id = todo.getId();
        this.title = todo.getTitle();
        this.createdAt = todo.getCreatedAt();
        this.deadLine = todo.getDeadLine();
        this.finishedAt = todo.getFinishedAt();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDeadLine() {
        return deadLine;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }
}