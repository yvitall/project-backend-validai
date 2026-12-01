# ValidAI - API de Gerenciamento e Emissão de Certificados

## 📌 Sobre o Projeto
API RESTful desenvolvida para instituições gerenciarem eventos acadêmicos, inscrições, validação de presença via QR Code e emissão de certificados, eliminando planilhas manuais e garantindo rastreabilidade.

## 🛠 Tecnologias Utilizadas
- **Java 21** e **Spring Boot 4**
- **Spring Data JPA** + **PostgreSQL 16** (Persistência)
- **Flyway** (Migrations versionadas)
- **Spring Security** (Autenticação JWT)
- **SpringDoc OpenAPI** (Swagger)
- **JUnit 5 + Mockito** (Testes automatizados)
- **Lombok** (Produtividade)

## ⚙️ Como Executar o Projeto
1. **Clone o repositório:**
   ```bash
   git clone https://github.com/yvitall/project-backend-validai.git
   ```
2. **Configure o Banco de Dados:**
    - Rode o container Docker para execução do Postgresql
    - Crie um banco PostgreSQL chamado `validai`.
    - Copie o arquivo `.env.example` para `.env` e preencha as variáveis:
     ```properties
     DB_URL=jdbc:postgresql://localhost:5432/validai
     DB_USER=seu_usuario
     DB_PASSWORD=sua_senha
     JWT_SECRET=seu_segredo_jwt
     JWT_EXPIRATION_SECONDS=7200
     ```
   - O Flyway criará as tabelas automaticamente na primeira execução.
3. **Execute a aplicação:**
   ```bash
   ./gradlew bootRun
   ```

## 📚 Documentação da API (Swagger)
Após iniciar a aplicação, acesse:
👉 **`http://localhost:8080/swagger-ui/index.html`**

## 🛣 Endpoints Principais
| Método | Endpoint | Descrição | Permissão |
| :--- | :--- | :--- | :--- |
| POST | `/api/v1/users/register` | Cadastro de usuário | Público |
| POST | `/api/v1/auth/login` | Autenticação (JWT) | Público |
| GET | `/api/v1/events` | Listagem de eventos (filtro por status) | Autenticado |
| POST | `/api/v1/events` | Criação de evento | ADMIN / ORGANIZER |
| PATCH | `/api/v1/events/{id}/cancel` | Cancelamento de evento | ADMIN / ORGANIZER (dono) |
| PUT | `/api/v1/users/me` | Atualização do próprio perfil | Autenticado |

## 🧪 Testes Automatizados
O projeto conta com **19 testes unitários** (JUnit + Mockito) cobrindo cenários positivos e negativos das regras de negócio (RN01 a RN13) para as camadas de `User` e `Event`.
Para executar:
```bash
./gradlew test
```

## 🗂 Estrutura do Projeto (Arquitetura em Camadas)
```
src/main/java/com/yvital/validai/
├── api/          # Controllers, DTOs e Mappers
├── domain/       # Entidades, Enums, Repositórios e Services (regras de negócio)
├── core/         # Configurações, Segurança e Tratamento global de erros
└── infra/        # (Futuro) QR Code / PDF / Storage
```
*Decisão arquitetural detalhada em `docs/arquitetura.md`.*

## 📦 Estratégia de Deploy e Persistência
- **Variáveis de ambiente:** o arquivo `.env.example` documenta todas as chaves necessárias, sem expor credenciais.
- **Banco de dados:** PostgreSQL 16, com schema evoluído via Flyway (migrations imutáveis).
- **Empacotamento:** `./gradlew build` gera o `.jar` executável para deploy em qualquer plataforma Java 21.
```