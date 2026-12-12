# Amore in Canto — API de Agendamento e Reservas

API RESTful desenvolvida em **Java 21** e **Spring Boot 4** para gerenciamento de usuários, controle de acesso e agendamento de reservas. O projeto foi estruturado com foco em integridade de dados, testes de integração com infraestrutura real e versionamento seguro de esquema de banco de dados.

---

## Arquitetura e Decisões Técnicas

O sistema segue uma arquitetura em camadas bem definida, isolando regras de domínio, persistência e exposição de recursos HTTP:

* **Integridade de Dados e Concorrência:** Uso de índices únicos *case-insensitive* (`LOWER(email)`) e *check constraints* diretamente no PostgreSQL para garantir consistência independentemente da origem da requisição.
* **Versionamento de Banco (Database-First Migrations):** Todas as alterações estruturais são rastreadas e aplicadas via **Flyway**, evitando divergências entre ambientes de desenvolvimento, testes e produção.
* **Testes de Integração Fidedignos:** A camada de persistência é validada contra instâncias reais do PostgreSQL utilizando **Testcontainers** (`@ServiceConnection`), eliminando falsos positivos comuns em bancos em memória (como H2) e garantindo que *queries* nativas, índices e migrações do Flyway funcionem exatamente como em produção.
* **Consultas Dinâmicas:** Suporte a filtros complexos e composição de regras de negócio (como verificação de conflitos de horários desconsiderando reservas canceladas ou pendentes) via **Spring Data JPA Specifications**.

---

## Stack Tecnológica

| Categoria | Tecnologia | Versão / Detalhes |
| :--- | :--- | :--- |
| **Linguagem** | Java | 21 (LTS) |
| **Framework** | Spring Boot | 4.1.x |
| **Persistência** | Spring Data JPA / Hibernate | 7.x |
| **Banco de Dados** | PostgreSQL | 16 |
| **Migrações** | Flyway | Versionamento SQL |
| **Segurança** | Spring Security | Autenticação e controle de *Roles* (`USER`, `ADMIN`) |
| **Validação** | Jakarta Bean Validation | Validação de payloads na entrada |
| **Testes** | JUnit 6, AssertJ, Testcontainers | Testes de integração com Docker |
| **Produtividade** | Lombok | Redução de código *boilerplate* |

---

## Estrutura do Projeto

```text
Agendamento-Amore-in-Canto/
└── agendamento/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/pk/agendamento/
    │   │   │   ├── config/          # Configurações de segurança e beans
    │   │   │   ├── controller/      # Endpoints REST e tratamento de requisições
    │   │   │   ├── domain/          # Entidades JPA e Enums (Usuario, Reserva, UserRole)
    │   │   │   ├── dto/             # Objetos de transferência de dados (Request/Response)
    │   │   │   ├── exception/       # Tratamento global de exceções (@RestControllerAdvice)
    │   │   │   ├── repository/      # Interfaces Spring Data JPA e Specifications
    │   │   │   └── service/         # Regras de negócio e transações
    │   │   └── resources/
    │   │       ├── db/migration/    # Scripts SQL do Flyway (V1__, V2__, ...)
    │   │       └── application.yml  # Configurações da aplicação
    │   └── test/
    │       └── java/com/pk/agendamento/
    │           └── repository/      # Testes de integração com Testcontainers
    └── pom.xml
```

---

## Pré-requisitos

Para executar e testar o projeto localmente, certifique-se de ter instalado:

* **JDK 21** (Eclipse Temurin / Adoptium ou equivalente)
* **Maven 3.9+** (ou utilize o wrapper `./mvnw` incluído no projeto)
* **Docker & Docker Compose** (obrigatório para subir o PostgreSQL local e executar a suíte de testes com Testcontainers)

---

## Configuração e Execução

### 1. Clonar o repositório

```bash
git clone https://github.com/pk-hue/Agendamento-Amore-in-Canto.git
cd Agendamento-Amore-in-Canto/agendamento
```

### 2. Configurar Variáveis de Ambiente

A aplicação utiliza variáveis de ambiente para credenciais sensíveis. Configure-as no seu sistema ou na sua IDE antes de iniciar:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/agendamento_db
export DB_USERNAME=postgres
export DB_PASSWORD=sua_senha_segura
```

*(Caso não sejam definidas, verifique os valores de fallback configurados no `application.properties` / `application.yml`).*

### 3. Executar a Aplicação

```bash
./mvnw spring-boot:run
```

Na inicialização, o **Flyway** aplicará automaticamente todas as migrações pendentes no banco de dados configurado.

---

## Executando os Testes

Os testes de integração sobem automaticamente um container efêmero do `postgres:16-alpine` via **Testcontainers**, aplicam as migrações do Flyway e destroem o ambiente ao finalizar.

Certifique-se de que o **Docker Desktop** (ou Docker Engine) esteja em execução e rode:

```bash
./mvnw test
```

---

## Modelo de Domínio (Visão Geral)

* **Usuario:** Gerencia credenciais, perfil de acesso (`role_usuario`) e garante unicidade de e-mail (*case-insensitive*). Possui relacionamento `OneToMany` com reservas.
* **Reserva:** Controla o período de agendamento, status da solicitação e vínculos com o usuário solicitante, aplicando regras de negócio para evitar sobreposição de horários ativos.

---

## Próximos Passos (Roadmap)

- [ ] Documentação interativa da API com OpenAPI / Swagger UI
- [ ] Implementação de autenticação stateless via JWT
- [ ] Cobertura de testes end-to-end (E2E) na camada de Controllers com `RestClient` / `MockMvc`
- [ ] Pipeline de CI no GitHub Actions executando a suíte de testes com Docker
