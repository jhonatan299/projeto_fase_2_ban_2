# Projeto - Fase 2 — Banco de Dados NoSQL (MongoDB)

Continuacao do projeto da Fase 1: o banco relacional PostgreSQL foi substituido por um banco **NoSQL orientado a documentos (MongoDB)**.
Aplicacao desenvolvida com **Spring Boot 3**, **Spring Data MongoDB** e **Lombok**, operando em modo Console / Terminal (CLI).

**Video de apresentacao:** https://www.youtube.com/watch?v=grCfbfwCgKM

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
