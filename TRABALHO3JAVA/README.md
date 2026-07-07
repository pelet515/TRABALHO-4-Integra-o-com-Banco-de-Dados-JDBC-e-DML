# TRABALHO 3 — Java: Cadastro de Pessoas (MVC + JDBC)

Sistema de cadastro de pessoas em JavaFX com arquitetura MVC e **persistência em banco de dados PostgreSQL via JDBC**, utilizando comandos DML puros (SQL) com `PreparedStatement` e `ResultSet`.

## Arquitetura

```
View (CadastroView) → Controller (PessoaController) → DAO (PessoaDAO) → Banco de Dados (PostgreSQL)
```

| Pacote | Classe | Responsabilidade |
|---|---|---|
| `model` | `Pessoa` | Entidade com propriedades JavaFX (id, nome, cpf, email, telefone) |
| `view` | `CadastroView` | Interface gráfica (formulário, botões e TableView) |
| `controller` | `PessoaController` | Liga os eventos da View às operações do DAO |
| `dao` | `PessoaDAO` | Comandos DML: INSERT, SELECT, UPDATE, DELETE |
| `util` | `ConnectionFactory` | Abertura da conexão JDBC (`java.sql.Connection`) |

## Funcionalidades (CRUD completo)

- **Salvar** → `INSERT INTO pessoa ...`
- **Listar** → `SELECT * FROM pessoa` (atualiza a TableView)
- **Editar** (bonificação) → `UPDATE pessoa SET ... WHERE id = ?`
- **Excluir** (bonificação) → `DELETE FROM pessoa WHERE id = ?`
- **Cancelar** → limpa os campos do formulário

## Como executar

### 1. Banco de dados (PostgreSQL)

1. Instale o PostgreSQL (https://www.postgresql.org/download/) mantendo a porta padrão `5432`.
2. Crie o banco `trabalho3` (pelo pgAdmin ou `CREATE DATABASE trabalho3;`).
3. Execute o script [`script.sql`](./script.sql) no banco `trabalho3` para criar a tabela `pessoa`.

### 2. Driver JDBC

1. Baixe o driver em https://jdbc.postgresql.org/download/ (`postgresql-42.7.x.jar`).
2. No IntelliJ: **File → Project Structure → Modules → Dependencies → + → JARs or Directories** e selecione o `.jar`.

### 3. Configurar a conexão

Em `util/ConnectionFactory.java`, ajuste a constante `PASSWORD` com a senha do usuário `postgres` definida na instalação.

### 4. Rodar

- (Opcional) Rode `ConnectionFactory` para testar a conexão — deve exibir "Conexão com o banco realizada com sucesso!".
- Rode `Main` (com o JavaFX SDK configurado nas VM options, como já usado no projeto).

## Boas práticas aplicadas

- `PreparedStatement` em todas as queries (previne SQL Injection).
- `try-with-resources` fechando `Connection`, `PreparedStatement` e `ResultSet` automaticamente.
- Tratamento de `SQLException` com mensagens exibidas na interface (`Alert`).
- DAO como única camada que acessa o banco (separação de responsabilidades).
