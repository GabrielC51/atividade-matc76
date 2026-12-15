# API REST de Gerenciamento de Chamados - Persistência, CRUD e DTOs
**MATC76 — Trabalho 02** (evolução do Trabalho 01)

## 1. Introdução

Este projeto evolui a API REST de chamados de suporte técnico desenvolvida no Trabalho 01. Naquela versão, os chamados ficavam em uma coleção Java na memória e eram perdidos ao reiniciar a aplicação.

Agora os dados são gravados em um banco **PostgreSQL**, acessado com **Spring Data JPA** por meio de um **Repository**. Foram adicionados os endpoints de atualização (`PUT`) e exclusão (`DELETE`), e a API passou a usar **DTOs** para separar os dados trocados com o cliente da entidade persistida.

Tecnologias: Java, Spring Boot, Spring Data JPA, PostgreSQL, Docker Compose e JSON.

## 2. Como configurar e executar

### Requisitos
- JDK compatível com o `pom.xml` (Java 25).
- Docker e Docker Compose (para o PostgreSQL).
- Maven Wrapper (já incluído).

### Passo 1 — Subir o banco de dados

Na raiz do projeto:

```bash
docker compose up -d
```

O `docker-compose.yml` cria um PostgreSQL 16 com:

| Item | Valor |
|---|---|
| Banco | `mata76` |
| Usuário | `mata76` |
| Senha | `mata76` |
| Porta no computador | `5433` (mapeada para a 5432 do container) |
| Volume | `postgres_data` (mantém os dados entre reinicializações) |

> Se a porta 5433 já estiver em uso, altere o mapeamento no `docker-compose.yml` e a URL em `src/main/resources/application.properties` para a mesma porta.

### Passo 2 — Executar a aplicação

```bash
./mvnw spring-boot:run
```

No Windows (PowerShell): `.\mvnw.cmd spring-boot:run`

A API fica disponível em `http://localhost:8080`. Na primeira execução, o `DataInitializer` cadastra 10 chamados fictícios, caso a tabela esteja vazia.

### Reiniciar do zero

Para apagar todos os dados e recomeçar: `docker compose down -v`.

## 3. Modelo de dados

Tabela `chamados`, gerada automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`):

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador gerado pelo banco (`IDENTITY`) |
| `titulo` | `String` | Descrição resumida do problema |
| `solicitante` | `String` | Quem abriu o chamado |
| `setor` | `String` | Departamento relacionado |
| `prioridade` | enum `Prioridade` | `BAIXA`, `MEDIA`, `ALTA` (gravada como texto) |
| `status` | enum `Status` | `ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO` (gravado como texto) |

## 4. Endpoints

| Método | Endpoint | Funcionalidade | Sucesso | Erro |
|---|---|---|---|---|
| GET | `/chamados` | Lista todos os chamados | 200 | — |
| GET | `/chamados/{id}` | Consulta por ID | 200 | 404 |
| GET | `/chamados/setor?nome=financeiro` | Filtra por setor | 200 | — |
| GET | `/chamados/prioridade?nivel=alta` | Filtra por prioridade | 200 | 400 (valor inválido) |
| GET | `/chamados/busca?texto=impressora` | Busca pelo título | 200 | — |
| GET | `/chamados/criticos` | Prioridade ALTA e não resolvidos | 200 | — |
| GET | `/chamados/resumo` | Quantidades por status | 200 | — |
| POST | `/chamados` | Cadastra um chamado | 201 | 400 (campos inválidos) |
| PUT | `/chamados/{id}` | Atualiza um chamado | 200 | 400 (campos inválidos), 404 |
| DELETE | `/chamados/{id}` | Exclui um chamado | 204 | 404 |

Os filtros de setor, prioridade e título ignoram diferença entre maiúsculas e minúsculas.

No `POST` e no `PUT`, `titulo`, `solicitante`, `setor` e `prioridade` são obrigatórios. Se algum faltar (ou vier em branco), a API retorna `400 Bad Request` e nada é gravado. O `status` é opcional. O `PUT` substitui os dados do chamado, então todos os campos obrigatórios devem ser enviados.

## 5. Testes e evidências

Todas as requisições abaixo foram executadas com a aplicação rodando em `http://localhost:8080`, usando `curl -i` para exibir o código HTTP e o corpo da resposta.

### 5.1. GET /chamados — Listar todos

```bash
curl -i http://localhost:8080/chamados
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
[
  {
    "id": 1,
    "titulo": "Impressora quebrada",
    "solicitante": "João",
    "setor": "financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Computador não liga",
    "solicitante": "Maria",
    "setor": "RH",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 3,
    "titulo": "Troca de teclado",
    "solicitante": "Pedro",
    "setor": "TI",
    "prioridade": "BAIXA",
    "status": "RESOLVIDO"
  },
  {
    "id": 4,
    "titulo": "Sistema lento",
    "solicitante": "Ana",
    "setor": "Vendas",
    "prioridade": "MEDIA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 5,
    "titulo": "Sem acesso à internet",
    "solicitante": "Lucas",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 6,
    "titulo": "Atualização de software",
    "solicitante": "Carla",
    "setor": "financeiro",
    "prioridade": "BAIXA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 7,
    "titulo": "Impressora atolando papel",
    "solicitante": "Rafael",
    "setor": "RH",
    "prioridade": "MEDIA",
    "status": "ABERTO"
  },
  {
    "id": 8,
    "titulo": "Monitor piscando",
    "solicitante": "Bianca",
    "setor": "Vendas",
    "prioridade": "ALTA",
    "status": "RESOLVIDO"
  },
  {
    "id": 9,
    "titulo": "Email não sincroniza",
    "solicitante": "Thiago",
    "setor": "TI",
    "prioridade": "MEDIA",
    "status": "ABERTO"
  },
  {
    "id": 10,
    "titulo": "Solicitação de novo mouse",
    "solicitante": "Julia",
    "setor": "financeiro",
    "prioridade": "BAIXA",
    "status": "RESOLVIDO"
  }
]
```

**Explicação:** retorna todos os chamados armazenados no PostgreSQL, incluindo os 10 cadastrados na inicialização.

### 5.2. GET /chamados/{id} — Consultar por ID

```bash
curl -i http://localhost:8080/chamados/1
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
{
  "id": 1,
  "titulo": "Impressora quebrada",
  "solicitante": "João",
  "setor": "financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

**Explicação:** o Repository busca o chamado pela chave primária (`findById`).

### 5.3. GET /chamados/999 — ID inexistente

```bash
curl -i http://localhost:8080/chamados/999
```

**Código HTTP:** `404 Not Found`

**Resposta:**
```json
{
  "timestamp": "2026-12-15T02:10:02.392Z",
  "status": 404,
  "error": "Not Found",
  "path": "/chamados/999"
}
```

**Explicação:** como o ID não existe, o Service lança `ResponseStatusException` com status 404.

### 5.4. GET /chamados/setor?nome=financeiro — Filtro por setor

```bash
curl -i "http://localhost:8080/chamados/setor?nome=financeiro"
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
[
  {
    "id": 1,
    "titulo": "Impressora quebrada",
    "solicitante": "João",
    "setor": "financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 6,
    "titulo": "Atualização de software",
    "solicitante": "Carla",
    "setor": "financeiro",
    "prioridade": "BAIXA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 10,
    "titulo": "Solicitação de novo mouse",
    "solicitante": "Julia",
    "setor": "financeiro",
    "prioridade": "BAIXA",
    "status": "RESOLVIDO"
  }
]
```

**Explicação:** usa `findBySetorIgnoreCase`; por isso `financeiro` encontra o setor mesmo que esteja gravado com outra capitalização.

### 5.5. GET /chamados/prioridade?nivel=alta — Filtro por prioridade

```bash
curl -i "http://localhost:8080/chamados/prioridade?nivel=alta"
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
[
  {
    "id": 1,
    "titulo": "Impressora quebrada",
    "solicitante": "João",
    "setor": "financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Computador não liga",
    "solicitante": "Maria",
    "setor": "RH",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 5,
    "titulo": "Sem acesso à internet",
    "solicitante": "Lucas",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 8,
    "titulo": "Monitor piscando",
    "solicitante": "Bianca",
    "setor": "Vendas",
    "prioridade": "ALTA",
    "status": "RESOLVIDO"
  }
]
```

**Explicação:** o texto recebido é convertido para o enum `Prioridade` e consultado com `findByPrioridade`.

### 5.6. GET /chamados/busca?texto=impressora — Busca pelo título

```bash
curl -i "http://localhost:8080/chamados/busca?texto=impressora"
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
[
  {
    "id": 1,
    "titulo": "Impressora quebrada",
    "solicitante": "João",
    "setor": "financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 7,
    "titulo": "Impressora atolando papel",
    "solicitante": "Rafael",
    "setor": "RH",
    "prioridade": "MEDIA",
    "status": "ABERTO"
  }
]
```

**Explicação:** usa `findByTituloContainingIgnoreCase`, que gera um `LIKE` sem diferenciar maiúsculas de minúsculas.

### 5.7. GET /chamados/criticos — Chamados críticos

```bash
curl -i http://localhost:8080/chamados/criticos
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
[
  {
    "id": 1,
    "titulo": "Impressora quebrada",
    "solicitante": "João",
    "setor": "financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Computador não liga",
    "solicitante": "Maria",
    "setor": "RH",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 5,
    "titulo": "Sem acesso à internet",
    "solicitante": "Lucas",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "ABERTO"
  }
]
```

**Explicação:** retorna chamados de prioridade `ALTA` cujo status é diferente de `RESOLVIDO` (`findByPrioridadeAndStatusNot`).

### 5.8. GET /chamados/resumo — Resumo por status

```bash
curl -i http://localhost:8080/chamados/resumo
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
{
  "abertos": 5,
  "emAndamento": 2,
  "resolvidos": 3,
  "total": 10
}
```

**Explicação:** o Repository agrupa os chamados por status com uma consulta JPQL (`GROUP BY`), e o Service monta o JSON com as quatro chaves do Trabalho 01.

### 5.9. POST /chamados — Cadastrar

```bash
curl -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Impressora do RH travando","solicitante":"Maria Silva","setor":"RH","prioridade":"MEDIA"}'
```

**Código HTTP:** `201 Created`

**Resposta:**
```json
{
  "id": 11,
  "titulo": "Impressora do RH travando",
  "solicitante": "Maria Silva",
  "setor": "RH",
  "prioridade": "MEDIA",
  "status": "ABERTO"
}
```

**Explicação:** o `ChamadoRequestDTO` é convertido em entidade e salvo; o `id` é gerado pelo banco. Sem `status` informado, o chamado nasce `ABERTO`.

### 5.10. PUT /chamados/{id} — Atualizar

Use o `id` retornado no cadastro (aqui, `11`).

```bash
curl -i -X PUT http://localhost:8080/chamados/11 \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Impressora do RH travando","solicitante":"Maria Silva","setor":"RH","prioridade":"ALTA","status":"EM_ANDAMENTO"}'
```

**Código HTTP:** `200 OK`

**Resposta:**
```json
{
  "id": 11,
  "titulo": "Impressora do RH travando",
  "solicitante": "Maria Silva",
  "setor": "RH",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```

**Explicação:** o chamado existente é carregado, seus campos são alterados e ele é salvo. O `id` permanece o mesmo, e nenhum registro novo é criado.

### 5.11. PUT /chamados/999 — Atualizar ID inexistente

```bash
curl -i -X PUT http://localhost:8080/chamados/999 \
  -H "Content-Type: application/json" \
  -d '{"titulo":"x","solicitante":"x","setor":"TI","prioridade":"BAIXA","status":"ABERTO"}'
```

**Código HTTP:** `404 Not Found`

**Resposta:**
```json
{
  "timestamp": "2026-12-15T02:10:03.573Z",
  "status": 404,
  "error": "Not Found",
  "path": "/chamados/999"
}
```

**Explicação:** não existe chamado com esse ID, então nada é criado ou alterado.

### 5.12. DELETE /chamados/{id} — Excluir

```bash
curl -i -X DELETE http://localhost:8080/chamados/11
```

**Código HTTP:** `204 No Content` (sem corpo)

**Explicação:** o registro é removido da tabela `chamados`.

### 5.13. Confirmação da exclusão — GET /chamados/11

```bash
curl -i http://localhost:8080/chamados/11
```

**Código HTTP:** `404 Not Found`

**Resposta:**
```json
{
  "timestamp": "2026-12-15T02:10:03.810Z",
  "status": 404,
  "error": "Not Found",
  "path": "/chamados/11"
}
```

**Explicação:** confirma que o chamado foi realmente removido do banco.

### 5.14. DELETE /chamados/999 — Excluir ID inexistente

```bash
curl -i -X DELETE http://localhost:8080/chamados/999
```

**Código HTTP:** `404 Not Found`

**Resposta:**
```json
{
  "timestamp": "2026-12-15T02:10:03.975Z",
  "status": 404,
  "error": "Not Found",
  "path": "/chamados/999"
}
```

### 5.15. Prova de persistência após reiniciar a aplicação

1. Cadastre um chamado e anote o `id`:
   ```bash
   curl -i -X POST http://localhost:8080/chamados \
     -H "Content-Type: application/json" \
     -d '{"titulo":"Teste de persistência","solicitante":"Equipe","setor":"TI","prioridade":"BAIXA"}'
   ```
   **Resposta:**
   ```json
   {
     "id": 12,
     "titulo": "Teste de persistência",
     "solicitante": "Equipe",
     "setor": "TI",
     "prioridade": "BAIXA",
     "status": "ABERTO"
   }
   ```
2. Pare a aplicação (`Ctrl+C`) e inicie novamente com `./mvnw spring-boot:run`. No log, deve aparecer `Banco já existente!`.
3. Consulte o chamado:
   ```bash
   curl -i http://localhost:8080/chamados/<id>
   ```
   **Código HTTP:** `200 OK`

   **Resposta:**
   ```json
   {
     "id": 12,
     "titulo": "Teste de persistência",
     "solicitante": "Equipe",
     "setor": "TI",
     "prioridade": "BAIXA",
     "status": "ABERTO"
   }
   ```

**Explicação:** o chamado continua disponível após a reinicialização porque está gravado no PostgreSQL, que roda em um processo separado da aplicação e guarda seus dados no volume `postgres_data`. A lista em memória do Trabalho 01 desaparecia com a JVM.

### 5.16. Validação — campos obrigatórios ausentes

```bash
curl -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{}'
```

**Código HTTP:** `400 Bad Request`

**Resposta:**
```json
{
  "timestamp": "2026-12-15T02:10:04.153Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/chamados"
}
```

```bash
curl -i -X PUT http://localhost:8080/chamados/2 \
  -H "Content-Type: application/json" \
  -d '{"status":"RESOLVIDO"}'
```

**Código HTTP:** `400 Bad Request`

**Resposta:**
```json
{
  "timestamp": "2026-12-15T02:10:04.250Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/chamados/2"
}
```

**Explicação:** `titulo`, `solicitante`, `setor` e `prioridade` são obrigatórios. Nada é gravado: o chamado 2 continua com os mesmos dados:

```json
{
  "id": 2,
  "titulo": "Computador não liga",
  "solicitante": "Maria",
  "setor": "RH",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

## 6. Análise técnica

### 6.1. Alterações em relação ao Trabalho 01

- **Persistência:** a lista Java em memória foi substituída por uma tabela no PostgreSQL.
- **Entidade JPA:** a classe `Chamado` passou a ser uma entidade (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`).
- **Repository:** foi criada a interface `ChamadoRepository`, que estende `JpaRepository`.
- **Camada Service:** `ChamadoService` concentra as regras e a conversão entre entidade e DTO. O Controller apenas recebe as requisições e devolve as respostas.
- **DTOs:** `ChamadoRequestDTO` (entrada) e `ChamadoResponseDTO` (saída).
- **Validação:** o `ChamadoRequestDTO` usa Bean Validation (`@NotBlank`, `@NotNull`) e o Controller usa `@Valid`.
- **Novos endpoints:** `PUT /chamados/{id}` e `DELETE /chamados/{id}`.
- **Dados iniciais:** o `DataInitializer` insere os 10 chamados de demonstração apenas se o banco estiver vazio, evitando duplicação a cada inicialização.
- **Configuração:** dependências `spring-boot-starter-data-jpa` e `postgresql`, `application.properties` com os dados da conexão e `docker-compose.yml` para o banco.
- Os 8 endpoints do Trabalho 01 foram mantidos, com a mesma estrutura de JSON (inclusive `/chamados/resumo`).

### 6.2. Como o Spring Data JPA e o Repository substituíram a coleção em memória

Antes, o controller guardava os chamados em uma `List` e filtrava com `stream()`. Agora, o `ChamadoRepository` (que estende `JpaRepository<Chamado, Long>`) recebe do Spring Data as operações `findAll`, `findById`, `save`, `deleteById`, `existsById` e `count`, sem precisar de implementação escrita à mão.

Os filtros viraram métodos derivados do nome, e o Spring Data gera a consulta SQL a partir dele:

| Método | Efeito |
|---|---|
| `findBySetorIgnoreCase` | filtro por setor |
| `findByPrioridade` | filtro por prioridade |
| `findByTituloContainingIgnoreCase` | busca por trecho do título |
| `findByPrioridadeAndStatusNot` | chamados críticos |

O resumo por status usa uma consulta JPQL com `@Query` e `GROUP BY`. O Service chama o Repository, e o Controller chama o Service.

### 6.3. Como funciona a persistência no PostgreSQL

O PostgreSQL roda em um container Docker, e a aplicação se conecta a ele por JDBC, com os dados definidos em `application.properties`. O Hibernate, que é a implementação do JPA, traduz as operações sobre a entidade `Chamado` em comandos SQL (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) sobre a tabela `chamados`.

Com `ddl-auto=update`, a tabela é criada automaticamente se não existir. A propriedade `show-sql=true` exibe no console os comandos executados. O `id` é gerado pelo banco (`GenerationType.IDENTITY`). Os enums são gravados como texto (`EnumType.STRING`), o que deixa a tabela legível e evita erros caso a ordem dos valores mude.

Os dados ficam no volume `postgres_data`, então continuam existindo mesmo se o container for parado e iniciado de novo. Só `docker compose down -v` os apaga.

### 6.4. Diferença entre entidade JPA e DTO

A **entidade** (`Chamado`) representa a tabela do banco e é gerenciada pelo JPA. Ela está acoplada ao esquema de dados e ao ciclo de vida da persistência.

O **DTO** (*Data Transfer Object*) representa o contrato da API: o que o cliente envia e o que ele recebe.

Separar os dois traz estas vantagens:
- a estrutura do banco pode mudar sem quebrar o contrato da API, e vice-versa;
- o cliente não consegue definir campos controlados pelo sistema. O `id`, por exemplo, não existe no `ChamadoRequestDTO`, então é sempre gerado pelo banco;
- a resposta expõe somente o que for necessário.

Neste projeto, `ChamadoRequestDTO` (sem `id`) é usado no `POST` e no `PUT`. `ChamadoResponseDTO` (com `id`) é usado em todas as respostas. Ambos são `record`s, e a conversão é feita no Service, pelos métodos `toEntity` e `toDTO`.

### 6.5. Como funcionam a atualização e a exclusão

**Atualização (`PUT /chamados/{id}`):**
1. O Service busca o chamado com `findById`. Se não existir, retorna **404**.
2. Os campos da entidade já carregada são alterados com os valores do DTO.
3. O `save` é chamado. Como a entidade já possui `id`, o JPA executa um `UPDATE` no mesmo registro, sem criar outro.
4. Retorna **200** com o chamado atualizado. Se o `status` não for informado no corpo, o status atual é mantido.

**Exclusão (`DELETE /chamados/{id}`):**
1. O Service verifica com `existsById`. Se o chamado não existir, retorna **404**.
2. O `deleteById` remove a linha da tabela.
3. Retorna **204 No Content**, sem corpo.

## 7. Estrutura do projeto

```text
src/main/java/br/ufba/matc76/atividade1/
├── Atividade1Application.java
├── config/DataInitializer.java
├── controller/ChamadoController.java
├── dto/ChamadoRequestDTO.java
├── dto/ChamadoResponseDTO.java
├── model/Chamado.java
├── model/Prioridade.java
├── model/Status.java
├── repository/ChamadoRepository.java
└── service/ChamadoService.java
```

## 8. Integrantes
- Gabriel C.
- Nathalia M.
- Thiago F.
