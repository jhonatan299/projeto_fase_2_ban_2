# Projeto - Fase 2 — Banco de Dados NoSQL (MongoDB)

Continuacao do projeto da Fase 1: o banco relacional PostgreSQL foi substituido por um banco **NoSQL orientado a documentos (MongoDB)**.
Aplicacao desenvolvida com **Spring Boot 3**, **Spring Data MongoDB** e **Lombok**, operando em modo Console / Terminal (CLI).

---

## Arquivos de Entrega

| Item | Arquivo |
|------|---------|
| (a) Codigo-fonte da aplicacao | `src/main/java/br/com/apostas/api/` |
| (b) Script de criacao do banco | `scripts/criar_banco_mongodb.js` |
| (c) Instrucoes de compilacao e execucao | este arquivo (`README.md`) |

---

## Como Compilar e Executar

### 1. Pre-requisitos
* **Java 17+** instalado.
* **MongoDB Community Server** (versao 6.0 ou superior) em execucao na porta `27017`.
* **MongoDB Shell (`mongosh`)** para executar o script de criacao do banco.
* Maven **nao** precisa estar instalado: o projeto inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`).

### 2. Clonar o Repositorio
```bash
git clone https://github.com/jhonatan299/projeto_fase_2_ban_2.git
cd projeto_fase_2_ban_2
```

### 3. Criar o Banco de Dados
Execute o script, que cria o banco `apostas_esportivas` com as colecoes, validacoes, indices e dados iniciais:
```bash
mongosh --file scripts/criar_banco_mongodb.js
```
> O script apaga e recria o banco `apostas_esportivas`, entao pode ser executado novamente para restaurar os dados iniciais.

*(Opcional)* Se o MongoDB estiver em outro endereco, ajuste `spring.data.mongodb.uri` em
`src/main/resources/application.properties`.

### 4. Compilar
* Windows: `mvnw.cmd clean package`
* Linux / macOS: `./mvnw clean package`

### 5. Executar a Aplicacao
* **Via terminal:**
  * Windows: `mvnw.cmd spring-boot:run`
  * Linux / macOS: `./mvnw spring-boot:run`
  * Ou, apos compilar: `java -jar target/projeto_api_1-1.0.0.jar`
* **Via IDE:** abra o projeto no **VS Code**, **IntelliJ** ou **Eclipse** e execute a classe
  `src/main/java/br/com/apostas/api/ProjetoApi1Application.java`

---

## Modelo de Dados (Fase 1 → Fase 2)

Cada tabela da Fase 1 virou uma colecao, com duas excecoes em que os dados passaram a ser **embutidos** no documento pai:

| PostgreSQL (Fase 1) | MongoDB (Fase 2) |
|---------------------|------------------|
| `usuario`, `esporte`, `competicao`, `competidor`, `mercado`, `opcao_aposta` | Colecoes de mesmo nome |
| `evento_esportivo` + `participacao` (N:N) | Colecao `evento_esportivo` com o array `competidores` (lista de `_id` de competidores) |
| `aposta` + `item_aposta` (1:N) | Colecao `aposta` com o array `itens` embutido |
| `SEQUENCE` / `SERIAL` | Colecao `contadores` (`{ _id: "<colecao>", seq: <ultimo id> }`), incrementada com `$inc` |
| `FOREIGN KEY` | Campos com o `_id` do documento referenciado (`@DocumentReference`); a integridade e verificada pela aplicacao antes de cada exclusao |
| `CHECK` / `NOT NULL` | Validadores `$jsonSchema` de cada colecao |
| `UNIQUE` / indices | Indices `uk_usuario_email`, `uk_esporte_nome` e indices sobre os campos de referencia |

Exemplo de documento da colecao `aposta`:
```json
{
  "_id": 3,
  "status": "GANHA",
  "dataHora": "2026-09-13T16:45:00",
  "valor": 50.00,
  "valorRetorno": 238.00,
  "usuario": 3,
  "itens": [
    { "coditem": 3, "oddcadastrada": 1.70, "resultado": "GANHA", "opcao": 26 },
    { "coditem": 4, "oddcadastrada": 2.80, "resultado": "GANHA", "opcao": 10 }
  ]
}
```
Como bilhete e itens ficam no mesmo documento, registrar ou liquidar uma aposta e uma unica gravacao atomica, sem precisar de transacao.

Os relatorios (menu 11) usam o **Aggregation Pipeline** do MongoDB (`$lookup`, `$unwind`, `$group`) no lugar dos `JOIN` / `GROUP BY` do SQL.
Eles estao em `src/main/java/br/com/apostas/api/repository/RelatorioRepository.java`.
