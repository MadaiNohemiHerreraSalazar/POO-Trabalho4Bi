# API de Tarefas (TodoList IF) — Spring Boot

Trabalho bimestral de POO — IFPR Cascavel. API REST com Controller, Service, Repository e DTOs.

## Arquitetura (caminho de uma requisição)

```
Cliente (Thunder Client)
   │  HTTP + JSON
   ▼
Controller  (TodoApiController)  → recebe a requisição, define status HTTP
   │  DTO
   ▼
Service     (TodoService)        → regras: cria Todo, altera finishedAt, converte para DTO
   │  entidade Todo
   ▼
Repository  (TodoRepository)     → acessa o banco (MySQL) via JPA
   ▼
Banco de dados
```

A resposta faz o caminho inverso: Repository → Service (converte `Todo` em `TodoResponseDTO`) → Controller (escolhe o status) → JSON.

## Onde está cada responsabilidade

| Classe | Responsabilidade |
| --- | --- |
| `TodoApiController` | Rotas, `@RequestBody`, `@PathVariable` e status HTTP (201, 204, 200) |
| `TodoService` | Gerar/definir dados da tarefa, alterar só `finishedAt`, converter entidade em DTO |
| `TodoRepository` | `save`, `findById`, `deleteById` e consultas por `finishedAt` nulo / não nulo |
| `Todo` | Entidade que representa a tabela (`createdAt` definido no construtor) |
| `TodoCreateDTO` | Entrada do POST: `title` e `deadLine` |
| `TodoFinishDTO` | Entrada do PATCH: `finishedAt` |
| `TodoResponseDTO` | Saída da API: `id`, `title`, `createdAt`, `deadLine`, `finishedAt` |

## Solução adotada para os DTOs

O DTO de resposta não tinha `finishedAt`. Separamos os DTOs por finalidade:

- **`TodoCreateDTO`** (entrada): só `title` e `deadLine`. O cliente não pode enviar `id`, `createdAt` nem `finishedAt`, pois o sistema os define.
- **`TodoFinishDTO`** (entrada): só `finishedAt`. Assim o PATCH altera apenas a data de conclusão.
- **`TodoResponseDTO`** (saída): passou a incluir `finishedAt`, permitindo ao cliente conferir a data registrada. Fica `null` enquanto a tarefa está pendente.

Vantagem: cada DTO expõe só o necessário e a entidade `Todo` nunca é exposta diretamente.

## Endpoints e exemplos

### 1. Inserir tarefa — `POST /api/todos` → 201
```json
{ "title": "Estudar Spring Boot", "deadLine": "2026-10-30T18:00:00" }
```
Resposta:
```json
{
  "id": 1,
  "title": "Estudar Spring Boot",
  "createdAt": "2026-10-22T09:00:00.123",
  "deadLine": "2026-10-30T18:00:00",
  "finishedAt": null
}
```

### 2. Excluir tarefa — `DELETE /api/todos/1` → 204 (sem corpo)

### 3. Informar conclusão — `PATCH /api/todos/1/conclusao` → 200
```json
{ "finishedAt": "2026-10-22T10:30:00" }
```
Resposta: a tarefa completa, agora com `"finishedAt": "2026-10-22T10:30:00"`.

### 4. Listas
- `GET /api/todos/concluidas` → 200, tarefas com `finishedAt` preenchido (ou `[]`)
- `GET /api/todos/pendentes` → 200, tarefas com `finishedAt` nulo (ou `[]`)
- `GET /api/todos` → 200, todas as tarefas

## Roteiro de teste (Thunder Client)
1. Cadastrar duas tarefas (POST).
2. Concluir uma delas (PATCH).
3. Consultar `/concluidas` e `/pendentes` e conferir a separação.
4. Conferir `finishedAt` na resposta do PATCH.
5. Excluir uma tarefa (DELETE) e consultar a listagem novamente.

## Como executar
Requisitos: JDK 21 e MySQL com banco `todolistif` (usuário/senha em `application.properties`).
```bash
./mvnw spring-boot:run
```