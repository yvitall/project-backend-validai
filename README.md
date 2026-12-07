# 🎓 ValidAI — Backend API

> **Status:** Versão `v1.0.0` (Entrega Final 2AV) — **Auth (JWT) + User + Event + Registration + Certificate** implementados, com **34 testes unitários**, CI no GitHub Actions e deploy no Render (MVP).  
> **Próxima etapa:** Integração com o **PWA mobile-first** e evolução do download de certificado para PDF.

O **ValidAI** é uma API RESTful para gestão de eventos acadêmicos: cadastro e autenticação de usuários, criação e gestão de eventos por organizadores, inscrição de participantes com QR Code único, validação de presença e emissão de certificados. Este repositório contém o **backend** que serve de base para o **PWA mobile-first** do projeto.

## 🌐 Links da Entrega (Produção e Evidências)

- **Repositório GitHub:** https://github.com/yvitall/project-backend-validai
- **API em Produção (HTTPS):** `https://validai-backend-qjtz.onrender.com`
- **Swagger / OpenAPI (Produção):** `https://validai-backend-qjtz.onrender.com/swagger-ui/index.html`
- **Versão / Tag de Entrega:** `v1.0.0`

## 🛠️ Stack

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Migrations-red?style=for-the-badge&logo=flyway&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![JUnit 5](https://img.shields.io/badge/JUnit_5-Tests-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-Mocks-4B5563?style=for-the-badge)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Github](https://img.shields.io/badge/Github-4B5563?style=for-the-badge&logo=github&logoColor)
![Git](https://img.shields.io/badge/Git-4B5563?style=for-the-badge&logo=git&logoColor)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-CI-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)
[![CI - Testes Automatizados](https://github.com/yvitall/project-backend-validai/actions/workflows/ci.yml/badge.svg)](https://github.com/yvitall/project-backend-validai/actions/workflows/ci.yml)

## 🏗️ Arquitetura (camadas)

```text
src/main/java/com/yvital/validai/
├── api/
│   ├── controller/   # Auth, User, Event, Registration e Certificate Controllers
│   ├── dto/          # Contratos de entrada (request) e saída (response) com Bean Validation
│   └── mapper/       # Conversão explícita entre Entidades e DTOs
├── core/
│   ├── config/       # SecurityConfig (stateless, BCrypt, @EnableMethodSecurity)
│   ├── exception/    # BusinessException, ResourceNotFoundException e GlobalExceptionHandler
│   └── security/     # TokenService (HMAC256), SecurityFilter e CustomUserDetailsService
└── domain/
    ├── enums/        # UserRole, StatusEvent, StatusRegistrations
    ├── model/        # Entidades JPA (User, Event, Registration, Certificate)
    ├── repository/   # Spring Data JPA Repositories
    └── service/      # Regras de negócio (RN01–RN13) e controle transacional
```

- **Controller:** recebe HTTP, valida DTO com `@Valid` e delega ao Service. Não contém regra de negócio.
- **Service:** concentra as regras (RN01–RN13), transações (`@Transactional`) e lança `BusinessException` ou `ResourceNotFoundException`.
- **Repository:** Spring Data JPA; consultas derivadas por nome de método.
- **GlobalExceptionHandler:** padroniza os erros em JSON (`message` e `status`), evitando stacktrace vazando para o cliente.

## ✅ O que já está funcionando

- **Autenticação JWT:** `/auth/login` retorna token Bearer (validade padrão de 2h); rotas protegidas por `@PreAuthorize`.
- **Usuários:** cadastro público (`POST /users/register`), perfil próprio (`GET/PUT /users/me`) e administração por `ADMIN` (listar com filtro por papel, alterar role, deletar).
- **Eventos:** listagem com filtro por status (`GET /events?status=ACTIVE`), criação por `ADMIN`/`ORGANIZER` e cancelamento com validação de propriedade (RN10).
- **Regras de Event:** data mínima para o dia seguinte (RN08), campos obrigatórios e título único por data (RN07), status `ACTIVE` na criação e bloqueio de edição/cancelamento de evento cancelado.
- **Inscrições:** inscrição com token QR único (UUID), bloqueio de duplicidade (RN04), de evento não ativo (RN09) e de evento lotado (RN11); cancelamento da própria inscrição (RN13); “Minhas inscrições” e lista de inscritos por evento.
- **Presença:** confirmação via QR Code por organizador do evento ou `ADMIN`, com registro de data/hora.
- **Certificados:** emissão única por inscrição com presença confirmada (RN05/RN12), código `CERT-XXXXXXXX` e download (MVP em `.txt`).
- **Tratamento de erros padronizado:** 400 para regra de negócio, 404 para recurso inexistente, 422 para validação de DTO e 403 para falta de permissão.
- **Testes:** **34 testes unitários** (JUnit + Mockito) cobrindo `UserService`, `EventService`, `RegistrationService` e `CertificateService`, com cenários positivos e negativos.
- **DevOps:** `compose.yaml` (PostgreSQL 16), `dockerfile` da aplicação, CI no GitHub Actions e deploy no Render.

> **Limitações conhecidas (MVP):**
> - `PUT /events/{id}`: a regra (`EventService.updateEvent`) está implementada e testada, mas a rota ainda não foi exposta no controller.
> - O download do certificado gera `.txt`; o PDF é evolução futura.
> - O campo `pdfUrl` retornado na emissão (`/api/v1/certificates/download/{code}`) não corresponde à rota real de download (`/api/v1/certificates/{id}/download`). Use a rota com `{id}`.
> - Login com credenciais inválidas retorna `404` (e não `401`), e requisições sem token válido recebem `403`.
> - RN13: o cancelamento de inscrição valida titular e status `ACTIVE`; a restrição “antes da data do evento” está prevista para refinamento.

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
POSTGRES_DB=validai_db
POSTGRES_USER=validai_user
POSTGRES_PASSWORD=validai_password

# Chave do JWT: longa e aleatória (ex.: openssl rand -base64 48)
SECRET_KEY_TOKEN=sua-chave-jwt

# Validade do token em segundos (7200 = 2h)
JWT_EXPIRATION_SECONDS=7200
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
Os testes unitários não precisam de banco nem de Docker. Para uma visão visual do relatório:
```text
build/reports/tests/test/index.html
```

### 6. Aplicação em container (opcional)
```bash
docker build -t validai-api .
docker run --rm -p 8080:8080 --env-file .env \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/validai_db \
  validai-api
```
O banco continua vindo do `docker compose up -d`; `host.docker.internal` permite que o container da API o alcance no Docker Desktop.

## 📚 Swagger / OpenAPI

Com a aplicação no ar:
👉 `http://localhost:8080/swagger-ui/index.html`

Fluxo rápido para testar endpoints protegidos (Insomnia ou Postman):
1. `POST /api/v1/users/register` → cria um participante.
2. `POST /api/v1/auth/login` → copie o `accessToken`.
3. Envie o cabeçalho `Authorization: Bearer <token>` nas demais requisições.
4. Para testar rotas de organizador, promova o usuário a `ORGANIZER` via `PATCH /api/v1/users/{id}/role` com um token de `ADMIN`.

> O Swagger UI documenta todos os endpoints, mas o botão **Authorize** (esquema Bearer) ainda não foi configurado; está no backlog técnico.

### Endpoints principais

| Método | Rota | Acesso |
|---|---|---|
| POST | `/api/v1/auth/login` | Público |
| POST | `/api/v1/users/register` | Público |
| GET | `/api/v1/users/me` | Autenticado |
| PUT | `/api/v1/users/me` | Autenticado |
| GET | `/api/v1/users/me/registrations` | Autenticado |
| GET | `/api/v1/users` | `ADMIN` |
| PATCH | `/api/v1/users/{id}/role` | `ADMIN` |
| DELETE | `/api/v1/users/{id}` | `ADMIN` |
| GET | `/api/v1/events` | Autenticado |
| POST | `/api/v1/events` | `ADMIN` / `ORGANIZER` |
| PATCH | `/api/v1/events/{id}/cancel` | `ADMIN` / `ORGANIZER` (dono) |
| POST | `/api/v1/events/{eventId}/registrations` | Autenticado |
| GET | `/api/v1/events/{eventId}/registrations` | `ADMIN` / `ORGANIZER` (dono) |
| PATCH | `/api/v1/events/{eventId}/registrations/confirm-attendance` | `ADMIN` / `ORGANIZER` (dono) |
| PATCH | `/api/v1/registrations/{id}/cancel` | Autenticado (titular) |
| POST | `/api/v1/certificates` | Titular, organizador do evento ou `ADMIN` |
| GET | `/api/v1/certificates/{id}/download` | Titular, organizador do evento ou `ADMIN` |

> `PUT /api/v1/events/{id}` (edição de evento) está previsto: a regra já existe no service, falta expor a rota.

## 🗺️ Roadmap (próximas sprints)

### Sprint 3 — Registration + Certificate ✅
- [x] `RegistrationService` com RN04 (duplicidade), RN09 (evento inativo), RN11 (lotação) e RN13 (cancelar a própria inscrição ativa).
- [x] `CertificateService` com RN05 (só emite com presença confirmada) e RN12 (data de emissão).
- [x] Geração de token QR opaco e único por inscrição (RNF07).
- [x] Testes unitários para os dois services.
- [x] Endpoints no Swagger.

### Sprint 4 — PWA
- [ ] Integrar o frontend.
- [ ] Login com JWT no `localStorage` e interceptor `axios`.
- [ ] Listagem de eventos, inscrição e “Minhas inscrições”.
- [ ] Configuração de CORS no backend para a origem do PWA.
- [ ] `manifest.json` + service worker básico.

### Sprint 5 — Deploy e apresentação
- [x] Dockerfile da aplicação.
- [x] Workflow de GitHub Actions: `./gradlew test` em push/PR.
- [x] Badge dinâmica de testes no README.
- [x] Deploy em produção (Render, HTTPS).
- [ ] Roteiro de demonstração ponta a ponta.

### Backlog técnico
- [ ] Expor `PUT /events/{id}` no controller.
- [ ] Certificado em PDF (OpenPDF) e correção do `pdfUrl`.
- [ ] Login inválido retornando `401` e handler de autenticação em JSON.
- [ ] Botão **Authorize** (Bearer) no Swagger.
- [ ] Dockerfile multi-stage e `.dockerignore` (hoje o `COPY . .` leva o contexto inteiro para a imagem).
- [ ] Testes de integração com Testcontainers.

## 🧪 Estratégia de testes

- **Unitários (JUnit + Mockito):** isolam o Service do banco. Cobrem regras de negócio e cenários de erro.
- **Integração (futuro):** `@SpringBootTest` + Testcontainers para validar o fluxo HTTP completo.
- **Manuais (Swagger/Insomnia):** validam segurança, status codes e serialização JSON.

Hoje o projeto tem **34 testes unitários**:

| Classe | Testes |
|---|---|
| `UserServiceTest` | 9 |
| `EventServiceTest` | 11 |
| `RegistrationServiceTest` | 9 |
| `CertificateServiceTest` | 5 |

> O `ValidaiApplicationTests.contextLoads` está desativado (`@Test` comentado), por isso o CI roda sem banco de dados.

---

## 🗄️ Persistência e deploy

- **Flyway:** migrations versionadas; `ddl-auto=validate` (sem criação “mágica” de tabelas).
- **Credenciais:** via variáveis de ambiente; `.env` fora do Git.
- **Empacotamento:** `./gradlew build` gera JAR executável; o `dockerfile` o empacota em imagem Java 21.
- **CI:** GitHub Actions roda `./gradlew test` em cada push e pull request para a `main`.
- **Deploy:** API publicada no Render com HTTPS (links no topo deste README).

---

## 👨‍💻 Autor

**Yuri Vital**  
Projeto acadêmico e de portfólio.   
[![GitHub](https://img.shields.io/badge/Github-4B5563?style=for-the-badge&logo=github&logoColor)](https://github.com/yvitall)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com/in/yurivitall/)
[![Email](https://img.shields.io/badge/Gmail-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:yvital.work@gmail.com)

