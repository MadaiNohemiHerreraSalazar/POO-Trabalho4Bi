package br.edu.ifpr.todolistif.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifpr.todolistif.dto.TodoCreateDTO;
import br.edu.ifpr.todolistif.dto.TodoFinishDTO;
import br.edu.ifpr.todolistif.dto.TodoResponseDTO;
import br.edu.ifpr.todolistif.model.Todo;
import br.edu.ifpr.todolistif.repository.TodoRepository;

/**
 * SERVICE: executa as operacoes e aplica as regras de negocio.
 *
 * Recebe DTOs do Controller, transforma em entidade Todo, pede ao
 * Repository para salvar/buscar e devolve DTOs de resposta.
 * O Controller NUNCA fala direto com o Repository: passa por aqui.
 */
@Service
public class TodoService {
    private final TodoRepository repository;

    // Injeção de dependência: o Spring entrega o repository pronto.
    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    // Lista todas as tarefas.
    public List<TodoResponseDTO> listar() {
        return converter(repository.findAll());
    }

    /**
     * 1) Inserir tarefa.
     * Regras: o ID e gerado pelo banco (@GeneratedValue), a data de criacao
     * e definida no construtor de Todo e finishedAt comeca null (pendente).
     * Aqui so copiamos o que veio do cliente: titulo e prazo.
     */
    public TodoResponseDTO criar(TodoCreateDTO dados) {
        Todo todo = new Todo(); // createdAt = agora; finishedAt = null
        todo.setTitle(dados.title());
        todo.setDeadLine(dados.deadLine());

        Todo salva = repository.save(todo); // aqui o banco gera o id
        return new TodoResponseDTO(salva);
    }

    // 2) Excluir tarefa pelo ID.
    public void excluir(Long id) {
        repository.deleteById(id);
    }

    /**
     * 3) Informar conclusion.
     * Busca a tarefa existente e altera SOMENTE finishedAt; título, prazo
     * e data de criação permanecem como estavam.
     */
    public TodoResponseDTO concluir(Long id, TodoFinishDTO dados) {
        Todo todo = repository.findById(id).orElseThrow();
        todo.setFinishedAt(dados.finishedAt());

        Todo salva = repository.save(todo);
        return new TodoResponseDTO(salva);
    }

    // 4a) Tarefas concluídas (finishedAt preenchido).
    public List<TodoResponseDTO> listarConcluidas() {
        return converter(repository.findByFinishedAtIsNotNull());
    }

    // 4b) Tarefas pendentes (finishedAt null).
    public List<TodoResponseDTO> listarPendentes() {
        return converter(repository.findByFinishedAtIsNull());
    }

    // Método auxiliar: transforma List<Todo> em List<TodoResponseDTO>.
    // Se a lista de entrada for vazia, la salida también es: []
    private List<TodoResponseDTO> converter(List<Todo> tarefas) {
        List<TodoResponseDTO> resposta = new ArrayList<>();
        for (Todo tarefa : tarefas) {
            resposta.add(new TodoResponseDTO(tarefa));
        }
        return resposta;
    }
}