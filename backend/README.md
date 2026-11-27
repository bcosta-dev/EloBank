# Elo Bank API

API em Java 21 e Spring Boot 3.5.16, com Gradle Wrapper e PostgreSQL.

## Requisitos

- JDK 21, com `JAVA_HOME` configurado e `java` no PATH.
- PostgreSQL em execução, com banco e usuário previamente criados.
- Acesso à internet para baixar Gradle e dependências na primeira execução.

## Configurar o banco

Defina as variáveis de ambiente antes de iniciar a aplicação:

| Variável | Valor esperado |
| --- | --- |
| `DB_URL` | URL JDBC, como `jdbc:postgresql://localhost:5432/elobank` |
| `DB_USERNAME` | Usuário do PostgreSQL |
| `DB_PASSWORD` | Senha do PostgreSQL |
| `PORT` | Porta HTTP opcional, padrão `8080` |

As credenciais devem ser fornecidas pelo ambiente. O arquivo
`application-example.properties` documenta as configurações, sem credenciais.
Não é necessário copiá-lo: `src/main/resources/application.properties` já lê as
variáveis. Arquivos `.env` não são carregados automaticamente.

## Executar

No PowerShell, dentro de `backend/`, após configurar as variáveis:

```powershell
.\gradlew.bat bootRun
```

Em Linux/macOS:

```shell
sh gradlew bootRun
```

A API responde a `GET http://localhost:8080/api/health` com HTTP 200:

```json
{"status":"UP"}
```

O endpoint confirma que a API responde. A conexão PostgreSQL é necessária para
inicializar a aplicação com JPA e Flyway; o endpoint não executa uma consulta ao banco.

## Autenticação de operadores

Para criar um operador inicial em desenvolvimento, forneça por variáveis de ambiente:

| Variável | Valor esperado |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` |
| `APP_AUTH_BOOTSTRAP_ENABLED` | `true` |
| `APP_AUTH_BOOTSTRAP_USERNAME` | Nome de login, de 3 a 100 caracteres (`A–Z`, `a–z`, `0–9`, `.`, `_`, `@`, `+`, `-`) |
| `APP_AUTH_BOOTSTRAP_PASSWORD` | Senha escolhida localmente, com pelo menos 12 caracteres e até 72 bytes em UTF-8 |

O bootstrap exige o perfil `dev` e habilitação explícita. A senha é gravada
apenas como hash BCrypt. Se o nome de login já existir, a conta é preservada.
Depois da primeira execução, remova as variáveis de bootstrap do ambiente.

1. Faça `GET /api/auth/csrf` e guarde o cookie de sessão e os campos `headerName` e `token` da resposta.
2. Envie `POST /api/auth/login` com o cookie, o token no cabeçalho indicado e os campos `username` e `password` no formato `application/x-www-form-urlencoded`. Um login válido retorna `204` e renova a sessão. Credenciais inválidas retornam `401`.
3. Use o cookie atualizado e faça novo `GET /api/auth/csrf` para obter o token das próximas requisições que alteram estado. `POST /api/auth/logout` encerra a sessão e retorna `204`.

O login é exclusivo de operadores. As rotas `/api/customers` e `/api/customers/**`
estão reservadas ao perfil `OPERATOR`, e o cadastro ainda não foi implementado.
O perfil `CUSTOMER` não tem acesso a essas rotas. Requisições sem token CSRF
válido são rejeitadas quando o método exige proteção. Use HTTPS fora do ambiente local.

## Testes e compilação

```powershell
.\gradlew.bat clean build
```

Em Linux/macOS, use `sh gradlew clean build`. Os testes JUnit 5 usam `@WebMvcTest`
para verificar as respostas e as regras de segurança sem exigir PostgreSQL.
O executável será gerado em `build/libs/elo-bank-api-0.1.0-SNAPSHOT.jar`.

## Organização

- `com.elobank.health` contém o endpoint inicial.
- `com.elobank.auth` concentra a segurança e a autenticação de operadores.
- `com.elobank.customers` e `com.elobank.accounts` reservam os pacotes para as próximas etapas.
- A migração Flyway `V1__create_auth_users.sql` cria a tabela de autenticação.
- O Hibernate está configurado com `ddl-auto=validate`; futuras alterações de
  esquema devem ser feitas por migrações.

