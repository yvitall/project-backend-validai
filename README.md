# 🎓 ValidAI — Backend API

> **Status:** Sprint 2 concluída — **User + Auth + Event** implementados e testados.  
> **Próxima sprint:** Registration + Certificate + integração com PWA.

O **ValidAI** é uma API RESTful para gestão de eventos acadêmicos: cadastro de usuários, criação de eventos por organizadores, inscrição de participantes, validação de presença via QR Code e emissão de certificados. Este repositório contém o **backend** que servirá de base para o **PWA mobile-first** do projeto.

## 🛠️ Stack

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Migrations-red?style=for-the-badge&logo=flyway&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![JUnit 5](https://img.shields.io/badge/JUnit_5-Tests-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-Mocks-4B5563?style=for-the-badge)
![Github](https://img.shields.io/badge/Github-4B5563?style=for-the-badge&logo=github&logoColor)
![Git](https://img.shields.io/badge/Git-4B5563?style=for-the-badge&logo=git&logoColor)

## 🏗️ Arquitetura (camadas)

```text
src/main/java/com/yvital/validai/
├── api/          # Controllers, DTOs (request/response) e Mappers
├── core/         # Configurações, Segurança/JWT e GlobalExceptionHandler
├── domain/       # Entidades, Enums, Repositórios e Services (regras de negócio)
└── infra/        # (Evolução futura) QR Code / PDF / Storage
```

- **Controller:** recebe HTTP, valida DTO com `@Valid` e delega ao Service. Não contém regra de negócio.
- **Service:** concentra as regras (RN01–RN13), transações (`@Transactional`) e lança `BusinessException` ou `ResourceNotFoundException`.
- **Repository:** Spring Data JPA; consultas derivadas por nome de método.
- **GlobalExceptionHandler:** padroniza todos os erros em JSON com `message` e `status`, evitando stacktrace vazando para o cliente.

## ✅ O que já está funcionando (Sprint 2)

- **Autenticação JWT:** `/auth/login` retorna token; rotas protegidas por `@PreAuthorize`.
- **Usuários:** cadastro público (`POST /users/register`), perfil próprio (`GET/PUT /users/me`) e administração por `ADMIN` (listar, alterar role, deletar).
- **Eventos:** listagem com filtro por status (`GET /events?status=ACTIVE`), criação por `ADMIN`/`ORGANIZER`, edição e cancelamento com validação de propriedade (RN10).
- **Regras de negócio de Event implementadas:** data mínima para o dia seguinte (RN08), campos obrigatórios (RN07), status `ACTIVE` na criação e bloqueio de edição/cancelamento de evento cancelado.
- **Tratamento de erros padronizado:** 400 para regra de negócio, 404 para recurso inexistente, 422 para validação de DTO e 403 para falta de permissão.
- **Testes:** **20 testes unitários** (JUnit + Mockito) cobrindo `UserService` e `EventService`, com cenários positivos e negativos.

> **Nota:** `Registration` e `Certificate` já têm model/repository, mas ainda não possuem Service/Controller completos. Eles são o foco da Sprint 3.

## 🚀 Como executar

### Pré-requisitos
- Java 21+
- Docker + Docker Compose
- Git

### 1. Clonar
```bash
git clone https://github.com/yvitall/project-backend-validai.git
cd project-backend-validai
```

### 2. Variáveis de ambiente
Crie `.env` a partir do `.env.example`:
```env
API_SECURITY_TOKEN_SECRET=sua-chave-jwt
POSTGRES_USER=validai_user
POSTGRES_PASSWORD=validai_password
POSTGRES_DB=validai_db
```
O `.env` **não deve ser commitado**; o `.env.example` serve como contrato sem credenciais.

### 3. Banco
```bash
docker compose up -d
```
O Flyway roda na subida da aplicação e cria/atualiza as tabelas.

### 4. Aplicação
```bash
./gradlew bootRun
```
API em `http://localhost:8080`.

### 5. Testes
```bash
./gradlew test
```
Para uma visão visual do relatório:
```text
build/reports/tests/test/index.html
```

## 📚 Swagger / OpenAPI

Com a aplicação no ar:
👉 `http://localhost:8080/swagger-ui.html`  

Fluxo rápido para testar endpoints protegidos:
1. `POST /auth/login` → copie o `accessToken`.
2. No Swagger, clique em **Authorize** e cole `Bearer <token>`.
3. Teste `POST /events`, `GET /events`, `PATCH /events/{id}/cancel`.

### Endpoints principais

| Método | Rota | Acesso |
|---|---|---|
| POST | `/api/v1/auth/login` | Público |
| POST | `/api/v1/users/register` | Público |
| GET | `/api/v1/users/me` | Autenticado |
| PUT | `/api/v1/users/me` | Autenticado |
| GET | `/api/v1/users` | `ADMIN` |
| PATCH | `/api/v1/users/{id}/role` | `ADMIN` |
| DELETE | `/api/v1/users/{id}` | `ADMIN` |
| GET | `/api/v1/events` | Autenticado |
| POST | `/api/v1/events` | `ADMIN` / `ORGANIZER` |
| PUT | `/api/v1/events/{id}` | `ADMIN` / `ORGANIZER` (dono) |
| PATCH | `/api/v1/events/{id}/cancel` | `ADMIN` / `ORGANIZER` (dono) |

> `Registration` e `Certificate` entram na Sprint 3: `POST /events/{id}/registrations`, `PATCH /registrations/{id}/cancel`, `POST /certificates`, `GET /certificates/{id}/download`.


## 🗺️ Roadmap (próximas sprints)

### Sprint 3 — Registration + Certificate
- [ ] `RegistrationService` com RN04 (duplicidade), RN09 (evento cancelado), RN11 (lotação) e RN13 (cancelar antes do evento).
- [ ] `CertificateService` com RN05 (só emite com presença confirmada) e RN12 (data de emissão).
- [ ] Geração de token QR opaco e único por inscrição (RNF07).
- [ ] Testes unitários para os dois services.
- [ ] Endpoints no Swagger.

### Sprint 4 — PWA
- [ ] Integrar o frontend.
- [ ] Login com JWT no `localStorage` e interceptor `axios`.
- [ ] Listagem de eventos, inscrição e “Minhas inscrições”.
- [ ] Configuração de CORS no backend para a origem do PWA.
- [ ] `manifest.json` + service worker básico.

### Sprint 5 — Deploy e apresentação
- [ ] Dockerfile da aplicação.
- [ ] Workflow de GitHub Actions: `./gradlew test` em push/PR.
- [ ] Badge dinâmica de testes no README.
- [ ] Roteiro de demonstração ponta a ponta.

## 🧪 Estratégia de testes

- **Unitários (JUnit + Mockito):** isolam o Service do banco. Cobrem regras de negócio e cenários de erro.
- **Integração (futuro):** `@SpringBootTest` + H2 ou Testcontainers para validar o fluxo HTTP completo.
- **Manuais (Swagger/Insomnia):** validam segurança, status codes e serialização JSON.

Hoje, o projeto tem **20 testes**; a meta é chegar a **25+** com Registration e Certificate.

---

## 🗄️ Persistência e deploy

- **Flyway:** migrations versionadas; `ddl-auto=validate` (sem criação “mágica” de tabelas).
- **Credenciais:** via variáveis de ambiente; `.env` fora do Git.
- **Empacotamento:** `./gradlew build` gera JAR executável.
- **CI (planejado):** GitHub Actions rodando `./gradlew test` em cada push.

---

## 👨‍💻 Autor

**Yuri Vital**  
Projeto acadêmico e de portfólio.   
[![GitHub](https://img.shields.io/badge/Github-4B5563?style=for-the-badge&logo=github&logoColor)](https://github.com/yvitall)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com/in/yurivitall/)
[![Email](https://img.shields.io/badge/Gmail-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:yvital.work@gmail.com)
