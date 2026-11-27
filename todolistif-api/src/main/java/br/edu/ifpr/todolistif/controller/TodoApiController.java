package br.edu.ifpr.todolistif.controller;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Pageable;      // NOVO: guarda page, size e sort
import org.springframework.data.web.PagedModel;       // NOVO: JSON estável da página
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpr.todolistif.dto.TodoCreateDTO;
import br.edu.ifpr.todolistif.dto.TodoFinishDTO;
import br.edu.ifpr.todolistif.dto.TodoResponseDTO;
import br.edu.ifpr.todolistif.service.TodoService;

/**
 * CONTROLLER: porta de entrada da API.
 *
 * Responsabilidades: receber a requisição HTTP (rota, JSON, parâmetros)
 * e definir a resposta HTTP (status e corpo). NÃO tem regra de negócio:
 * delega tudo para a Service.
 *
 * @RestController -> devolve dados (JSON), não páginas HTML.
 * @RequestMapping -> prefixo comum de todas as rotas desta classe.
 */
@RestController
@RequestMapping("/api/todos")
public class TodoApiController {
    private final TodoService service;

    // O Controller acessa os dados por meio da Service (nunca do Repository).
    public TodoApiController(TodoService service) {
        this.service = service;
    }

    /**
     * GET /api/todos?page=0&size=5&sort=deadLine,asc -> 200 + página de tarefas.
     *
     * O Spring MVC cria o Pageable sozinho a partir dos parâmetros da URL.
     * Sem parâmetros: page=0, size=20, sem ordenação.
     *
     * PagedModel gera um JSON estável com "content" (as tarefas da página)
     * e "page" (size, number, totalElements, totalPages). Devolver a Page
     * direto não é recomendado, porque o JSON dela pode mudar entre versões.
     */
    @GetMapping
    public PagedModel<TodoResponseDTO> listar(Pageable pageable) {
        return new PagedModel<>(service.listar(pageable));
    }

    /**
     * 1) POST /api/todos -> status 201 (Created) + tarefa cadastrada.
     */
    @PostMapping
    public ResponseEntity<TodoResponseDTO> criar(@RequestBody TodoCreateDTO dados) {
        TodoResponseDTO criada = service.criar(dados);
        return ResponseEntity
                .created(URI.create("/api/todos/" + criada.getId()))
                .body(criada);
    }

    /**
     * 2) DELETE /api/todos/{id} -> status 204 (No Content), sem corpo.
     * @PathVariable pega o {id} da URL.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 3) PATCH /api/todos/{id}/conclusao -> status 200 + tarefa atualizada.
     */
    @PatchMapping("/{id}/conclusao")
    public ResponseEntity<TodoResponseDTO> concluir(@PathVariable Long id,
            @RequestBody TodoFinishDTO dados) {
        return ResponseEntity.ok(service.concluir(id, dados));
    }

    // 4a) GET /api/todos/concluidas -> 200 + lista (vazia = [])
    @GetMapping("/concluidas")
    public ResponseEntity<List<TodoResponseDTO>> concluidas() {
        return ResponseEntity.ok(service.listarConcluidas());
    }

    // 4b) GET /api/todos/pendentes -> 200 + lista (vazia = [])
    @GetMapping("/pendentes")
    public ResponseEntity<List<TodoResponseDTO>> pendentes() {
        return ResponseEntity.ok(service.listarPendentes());
    }
}