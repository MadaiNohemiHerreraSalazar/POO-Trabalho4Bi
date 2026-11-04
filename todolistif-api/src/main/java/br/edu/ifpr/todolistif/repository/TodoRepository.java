package br.edu.ifpr.todolistif.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifpr.todolistif.model.Todo;

/**
 * REPOSITORY: unica camada que conversa con el banco de dados.
 * Os dois metodos abaixo sao "query methods": o Spring Data le o NOME do
 * metodo e gera o SQL sozinho.
 */
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // tarefas concluídas
    List<Todo> findByFinishedAtIsNotNull();

    // tarefas pendentes
    List<Todo> findByFinishedAtIsNull();
}