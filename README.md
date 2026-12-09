# Payment Service

Projeto criado com a finalide de demonstrar Testes em Microsserviços com Spring Boot.

### Visão geral da arquitetura do projeto

O fluxo principal de uma requisição segue o padrão em camadas:

`Cliente HTTP` → [`PaymentController`](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/controller/PaymentController.java) → [`PaymentService`](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/service/PaymentService.java) → [`PaymentLimitValidator`](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/validator/PaymentLimitValidator.java) & [`PaymentRepository`](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/repository/PaymentRepository.java) → `Banco H2`\
*(com erros capturados globalmente em* [*`GlobalExceptionHandler`*](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/exceptions/GlobalExceptionHandler.java)*)*

---

### Arquivos comentados

#### Inicialização e Configuração

- [PaymentSystemApplication.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/PaymentSystemApplication.java) — ponto de entrada da aplicação, `@SpringBootApplication`, `@EnableAsync` e ciclo de inicialização do método `main`.
- [DataInitializer.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/DataInitializer.java) — carga inicial no banco H2 via `CommandLineRunner`, injeção por construtor e padrão Builder.
- [OpenApiConfig.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/config/OpenApiConfig.java) — registro explícito dos beans do SpringDoc/Swagger UI.
- [application.yaml](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/resources/application.yaml) — configurações de H2 em memória, console `/h2-console`, Hibernate/JPA, logs e Swagger UI.
- [openapi.yaml](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/resources/static/openapi.yaml) — cabeçalho explicativo sobre o contrato estático OpenAPI 3.0.1.
- [pom.xml](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/pom.xml) — explicação de cada dependência (Web, JPA, Validation, H2, Lombok, ModelMapper, SpringDoc, Test) e plugins (Compiler, SpotBugs, PMD).

#### Camada Web (Controller e DTOs)

- [PaymentController.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/controller/PaymentController.java) — explicação de todos os 5 endpoints REST (`POST`, `GET`, `GET /{id}`, `GET /payer/{payerId}`, `PUT /{id}`), `@Valid`, `@RequestBody`, `@PathVariable` e status HTTP.
- [PaymentRequest.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/dto/PaymentRequest.java) — DTO de entrada de criação, por que usar DTO e `BigDecimal`, e validações `@NotNull`/`@Positive`.
- [PaymentResponse.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/dto/PaymentResponse.java) — DTO de saída e por que `@NoArgsConstructor` é exigido por ModelMapper e Jackson.
- [PaymentUpdateRequest.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/dto/PaymentUpdateRequest.java) — DTO específico para atualização restrita ao campo `status`.

#### Camada de Negócio e Validação

- [PaymentService.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/service/PaymentService.java) — passo a passo de criação, atualização, buscas, Streams, `@Transactional`, `ModelMapper` e cálculo da janela diária em `checkDailyLimit`.
- [PaymentLimitValidator.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/validator/PaymentLimitValidator.java) — regra isolada de limite (R$ 2.000,00), uso de `BigDecimal.compareTo` e análise de valores de borda.

#### Modelo de Domínio e Persistência

- [Payment.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/model/Payment.java) — entidade JPA mapeada para a tabela `payments`, `@Enumerated(EnumType.STRING)`, `updatable = false` e callback `@PrePersist`.
- [PaymentSource.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/model/enums/PaymentSource.java) e [PaymentStatus.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/model/enums/PaymentStatus.java) — explicação dos enums e suas constantes.
- [PaymentRepository.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/repository/PaymentRepository.java) — como o Spring Data JPA implementa a interface, consulta JPQL com `COALESCE(SUM(...), 0)` e derived query `findAllByPayerId`.

#### Tratamento de Exceções e Testes

- [GlobalExceptionHandler.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/exceptions/GlobalExceptionHandler.java) — `@ControllerAdvice` e `@ExceptionHandler` mapeando erros de validação (400), limite excedido (400) e não encontrado (404).
- [PaymentLimitException.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/exceptions/PaymentLimitException.java) e [PaymentNotFoundException.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/main/java/com/alexandre/paymentservice/exceptions/PaymentNotFoundException.java) — por que exceções de domínio estendem `RuntimeException`.
- [PaymentSystemApplicationTests.java](file:///home/alexandre/Projetos-Pratica-UNIPDS/Testes-Automatizados/payment-system/src/test/java/com/alexandre/paymentservice/PaymentSystemApplicationTests.java) — explicação do smoke test com `@SpringBootTest`.