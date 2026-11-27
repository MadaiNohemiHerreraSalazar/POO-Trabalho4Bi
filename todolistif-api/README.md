# API de Tarefas (TodoList IF) — Spring Boot

Trabalho bimestral de POO — IFPR Cascavel. API REST com Controller, Service, Repository e DTOs.

## Arquitetura (caminho de uma requisição)

```
Cliente (Thunder Client)
   │  HTTP + JSON (+ page, size, sort na listagem)
   ▼
Controller  (TodoApiController)  → recebe a requisição, monta o Pageable, define status HTTP
   │  DTO / Pageable
   ▼
Service     (TodoService)        → regras: cria Todo, altera finishedAt, converte para DTO
   │  entidade Todo / Pageable
   ▼
Repository  (TodoRepository)     → acessa o banco (MySQL) via JPA
   ▼
Banco de dados
```

A resposta faz o caminho inverso: Repository → Service (converte `Todo` em `TodoResponseDTO`) → Controller (escolhe o status) → JSON.

## Onde está cada responsabilidade

| Classe | Responsabilidade |
| --- | --- |
| `TodoApiController` | Rotas, `@RequestBody`, `@PathVariable`, `Pageable` e status HTTP (201, 204, 200) |
| `TodoService` | Gerar/definir dados da tarefa, alterar só `finishedAt`, paginar a listagem, converter entidade em DTO |
| `TodoRepository` | `save`, `findById`, `deleteById`, `findAll(Pageable)` e consultas por `finishedAt` nulo / não nulo |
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

## Paginação e ordenação

A listagem `GET /api/todos` não devolve mais todas as tarefas de uma vez. Ela aceita parâmetros na URL:

| Parâmetro | Significado | Padrão |
| --- | --- | --- |
| `page` | Número da página (começa em **0**) | `0` |
| `size` | Quantidade de tarefas por página | `20` |
| `sort` | Campo e direção: `campo,asc` ou `campo,desc` | sem ordenação |

Exemplo: `GET /api/todos?page=0&size=5&sort=deadLine,asc`

> O nome em `sort` deve ser igual ao atributo da entidade `Todo`: `deadLine` (com **L** maiúsculo).

### Como funciona

1. O Spring MVC transforma `page`, `size` e `sort` em um objeto `Pageable` (argumento do método do Controller).
2. O Controller passa o `Pageable` para a Service.
3. A Service chama `repository.findAll(pageable)`, que devolve uma `Page<Todo>` (o banco só traz a página pedida).
4. `Page.map(TodoResponseDTO::new)` converte cada `Todo` em DTO, mantendo os metadados.
5. O Controller embrulha o resultado em um `PagedModel`, que gera um JSON estável.

Nenhuma alteração foi necessária em `Todo`, nos DTOs, no `TodoRepository` ou no `pom.xml`: o `JpaRepository` já oferece `findAll(Pageable)` e o Spring Boot já registra o resolvedor de `Pageable`.

### Formato da resposta

```json
{
  "content": [
    { "id": 2, "title": "Tarefa B", "createdAt": "...", "deadLine": "2026-12-01T18:00:00", "finishedAt": null }
  ],
  "page": {
    "size": 5,
    "number": 0,
    "totalElements": 6,
    "totalPages": 2
  }
}
```

- `content`: as tarefas da página atual.
- `page.number`: página atual.
- `page.size`: tamanho da página.
- `page.totalElements`: total de tarefas cadastradas.
- **`page.totalPages`**: total de páginas (é aqui que o cliente descobre quantas páginas existem).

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
- `GET /api/todos?page=0&size=5&sort=deadLine,asc` → 200, tarefas **paginadas e ordenadas** (formato `content` + `page`, veja a seção acima)
- `GET /api/todos/concluidas` → 200, tarefas com `finishedAt` preenchido (ou `[]`)
- `GET /api/todos/pendentes` → 200, tarefas com `finishedAt` nulo (ou `[]`)

## Roteiro de teste (Thunder Client)
1. Cadastrar duas tarefas (POST).
2. Concluir uma delas (PATCH).
3. Consultar `/concluidas` e `/pendentes` e conferir a separação.
4. Conferir `finishedAt` na resposta do PATCH.
5. Excluir uma tarefa (DELETE) e consultar a listagem novamente.

### Teste de paginação e ordenação
1. Cadastrar **6 tarefas** com prazos diferentes e fora de ordem:

   | Título | deadLine |
   | --- | --- |
   | Tarefa A | 2026-12-10T18:00:00 |
   | Tarefa B | 2026-12-01T18:00:00 |
   | Tarefa C | 2026-12-20T18:00:00 |
   | Tarefa D | 2026-12-05T18:00:00 |
   | Tarefa E | 2026-12-15T18:00:00 |
   | Tarefa F | 2026-12-03T18:00:00 |

2. `GET /api/todos?page=0&size=5&sort=deadLine,asc` → 5 tarefas, na ordem **B, F, D, A, E**.
3. `GET /api/todos?page=1&size=5&sort=deadLine,asc` → 1 tarefa: **C**.
4. Em ambas as respostas, conferir `page.totalElements = 6` e `page.totalPages = 2`.

## Como executar
Requisitos: JDK 21. O `application.properties` define `spring.profiles.active=local`, então por padrão a API usa o banco **H2 em memória** (os dados somem ao reiniciar). Para usar **MySQL**, crie o banco `todolistif` (usuário/senha em `application.properties`) e remova ou troque o perfil `local`.
```bash
./mvnw spring-boot:run
```