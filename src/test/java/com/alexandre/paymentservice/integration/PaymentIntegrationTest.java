package com.alexandre.paymentservice.integration;

import com.alexandre.paymentservice.dto.PaymentRequest;
import com.alexandre.paymentservice.dto.PaymentResponse;
import com.alexandre.paymentservice.dto.PaymentUpdateRequest;
import com.alexandre.paymentservice.model.Payment;
import com.alexandre.paymentservice.model.enums.PaymentSource;
import com.alexandre.paymentservice.model.enums.PaymentStatus;
import com.alexandre.paymentservice.repository.PaymentRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static com.alexandre.paymentservice.model.enums.PaymentSource.CREDIT_CARD;
import static com.alexandre.paymentservice.model.enums.PaymentSource.PIX;
import static com.alexandre.paymentservice.model.enums.PaymentStatus.PAID;
import static com.alexandre.paymentservice.model.enums.PaymentStatus.PENDING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Classe de Testes de Integração (Integration Tests) para os endpoints REST de pagamentos ({@code /api/payments}).
 *
 * Qual a diferença entre Teste Unitário e Teste de Integração?
 * - Teste Unitário (ex: {@code PaymentServiceTest}, {@code PaymentLimitValidatorTest}): testa uma única classe
 *   isolada em memória, simulando (mockando) suas dependências com Mockito. Não sobe o Spring nem usa banco real.
 * - Teste de Integração (esta classe): sobe o contexto real do Spring Boot e testa o fluxo completo de ponta a ponta
 *   (Requisição HTTP -> {@code PaymentController} -> {@code PaymentService} -> {@code PaymentRepository} -> Banco H2
 *   -> Resposta HTTP JSON), garantindo que todas as camadas conversam corretamente entre si.
 *
 * Anotações da classe:
 * - {@code @SpringBootTest}: Inicia o contexto completo da aplicação Spring Boot para os testes (carrega beans,
 *   controllers, services, repositories, JPA/Hibernate e o banco H2 em memória).
 * - {@code @AutoConfigureMockMvc}: Configura e disponibiliza automaticamente o bean {@link MockMvc}, permitindo
 *   simular chamadas HTTP (GET, POST, PUT, DELETE) diretamente contra o {@code DispatcherServlet} do Spring MVC,
 *   sem precisar abrir uma porta TCP de servidor real — o que deixa os testes mais rápidos e confiáveis.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PaymentIntegrationTest {

    /**
     * Cliente HTTP simulado do Spring Test usado para disparar requisições contra os endpoints da API
     * (ex: {@code mockMvc.perform(get("/api/payments"))}) e validar status HTTP, cabeçalhos e corpo JSON.
     *
     * {@code @Autowired}: Pede ao Spring para injetar automaticamente a instância configurada pelo {@code @AutoConfigureMockMvc}.
     */
    @Autowired
    protected MockMvc mockMvc;

    /**
     * Repositório JPA real conectado ao banco de dados H2 em memória.
     * Nos testes de integração, ele é usado para:
     * 1. Limpar o banco antes de cada teste ({@code deleteAll()}), garantindo isolamento.
     * 2. Preparar pré-condições (Arrange), inserindo registros diretamente no banco antes de chamar o endpoint.
     */
    @Autowired
    protected PaymentRepository paymentRepository;

    /**
     * Utilitário do Jackson ({@code tools.jackson.databind.ObjectMapper} no Spring Boot 4 / Jackson 3)
     * responsável por converter objetos Java em texto JSON (serialização via {@code writeValueAsString})
     * e converter respostas JSON de volta em objetos/listas Java (desserialização via {@code readValue}).
     */
    @Autowired
    private ObjectMapper mapper;

    /**
     * Método de ciclo de vida do JUnit 5 executado automaticamente ANTES de cada método {@code @Test}.
     *
     * Por que limpar o banco de dados antes de cada teste?
     * - Isolamento entre testes (Princípio FIRST - Independent): um teste não pode depender nem ser afetado
     *   pelos dados inseridos por outro teste anterior.
     * - Além disso, a classe {@code DataInitializer} insere 1 pagamento inicial na subida da aplicação;
     *   limpando a tabela aqui, cada teste começa sempre com o banco 100% vazio e previsível.
     */
    @BeforeEach
    void cleanDatabase() {
        // Remove todos os registros da tabela "payments" antes da execução de cada teste.
        paymentRepository.deleteAll();
    }

    /**
     * Valida o fluxo completo de criação de um novo pagamento via {@code POST /api/payments}.
     *
     * Estratégia de validação utilizada neste teste: Desserialização com {@link ObjectMapper} + AssertJ.
     * Em vez de validar campo a campo com {@code jsonPath}, lemos a String JSON da resposta, convertemos
     * em um objeto {@link PaymentResponse} e fazemos asserções fortemente tipadas com {@code assertThat(...)}.
     *
     * Passo a passo (padrão AAA - Arrange, Act, Assert):
     * 1. Arrange: Monta um {@link PaymentRequest} válido com pagador, meio PIX e valor 100.50.
     * 2. Act: Envia {@code POST /api/payments} com cabeçalho {@code Content-Type: application/json} e o DTO serializado.
     * 3. Assert: Verifica HTTP {@code 201 Created}, converte o corpo JSON para {@link PaymentResponse} e valida
     *    que o ID foi gerado pelo banco, os dados enviados foram preservados e o status inicial é {@code PENDING}.
     */
    @Test
    @DisplayName("Should create a new payment and return 201 Created")
    void createPayment() throws Exception {

        // Arrange: cria o DTO de entrada que será enviado no corpo (body) da requisição POST.
        var paymentRequest = PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PIX)
                .amount(BigDecimal.valueOf(100.50))
                .build();

        // Act: executa o POST convertendo o objeto Java em JSON e captura o corpo JSON retornado como String.
        var responseInJson = mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isCreated()) // Valida código HTTP 201 Created.
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Desserializa a String JSON da resposta para o DTO PaymentResponse.
        PaymentResponse paymentResponse = mapper.readValue(responseInJson, PaymentResponse.class);

        // Assert: verifica que o ID foi preenchido automaticamente e todos os campos correspondem ao esperado.
        assertThat(paymentResponse.getId()).isNotNull();
        assertThat(paymentResponse.getPayerId()).isEqualTo(paymentRequest.getPayerId());
        assertThat(paymentResponse.getPaymentSource()).isEqualTo(paymentRequest.getPaymentSource());
        assertThat(paymentResponse.getAmount()).isEqualTo(paymentRequest.getAmount());
        assertThat(paymentResponse.getStatus()).isEqualTo(PENDING);

    }

    /**
     * Valida a busca de um pagamento específico pelo seu ID via {@code GET /api/payments/{paymentId}}.
     *
     * Estratégia de validação utilizada neste teste: JSONPath + Hamcrest Matchers ({@code is(...)}).
     * O símbolo {@code $} representa a raiz do documento JSON retornado (neste caso, um único objeto JSON),
     * e {@code $.campo} acessa diretamente a propriedade desejada sem precisar desserializar o objeto.
     *
     * Passo a passo:
     * 1. Arrange: Salva um pagamento diretamente no banco H2 via {@code paymentRepository.save(...)}.
     * 2. Act: Executa {@code GET /api/payments/{paymentId}} passando o ID gerado pelo banco.
     * 3. Assert: Valida status HTTP {@code 200 OK} e confere cada campo do JSON retornado via {@code jsonPath}.
     */
    @Test
    @DisplayName("Should find payment by ID and return 200 OK")
    void getPaymentById() throws Exception {

        // Arrange (pré-condição): cria e persiste um pagamento diretamente no banco de dados.
        var payment = Payment.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PIX)
                .amount(new BigDecimal("100.00"))
                .status(PENDING)
                .build();

        var savedPayment = paymentRepository.save(payment);

        // Act & Assert: consulta pelo ID salvo e valida o status 200 OK e os atributos do objeto JSON retornado.
        mockMvc.perform(get("/api/payments/{paymentId}", savedPayment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payerId", is(savedPayment.getPayerId().toString())))
                .andExpect(jsonPath("$.paymentSource", is(savedPayment.getPaymentSource().name())))
                // Nota: o JSONPath interpreta números decimais do JSON como Double, por isso usamos doubleValue().
                .andExpect(jsonPath("$.amount", is(savedPayment.getAmount().doubleValue())))
                .andExpect(jsonPath("$.status", is(savedPayment.getStatus().name())));
    }

    /**
     * Valida o cenário negativo (caminho de erro) ao buscar um pagamento cujo ID não existe no banco.
     *
     * O que este teste garante na prática?
     * - Que o {@code PaymentService} lança {@code PaymentNotFoundException} quando {@code findById} retorna vazio;
     * - Que o {@code GlobalExceptionHandler} intercepta essa exceção e traduz corretamente para HTTP {@code 404 Not Found}.
     */
    @Test
    @DisplayName("Should return 404 when payment not found")
    void getPayment_ShouldReturn404WhenNotFound() throws Exception {
        // Como o @BeforeEach limpou a tabela, qualquer ID gerado aleatoriamente não existirá no banco.
        var nonExistentId = new Random().nextLong();

        // Executa o GET para um ID inexistente e valida o retorno HTTP 404 Not Found.
        mockMvc.perform(get("/api/payments/{paymentId}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    /**
     * Valida a listagem de todos os pagamentos de um pagador específico via {@code GET /api/payments/payer/{payerId}}.
     *
     * Conceitos importantes demonstrados neste teste:
     * - Persistência em lote com {@code paymentRepository.saveAll(List.of(...))}.
     * - Desserialização de uma LISTA JSON ({@code List<PaymentResponse>}) usando {@code constructCollectionType}:
     *   em Java, devido ao Type Erasure dos Generics, não podemos passar {@code List<PaymentResponse>.class}
     *   diretamente; por isso informamos ao {@code TypeFactory} do Jackson que o tipo alvo é uma {@code List}
     *   cujos elementos são {@link PaymentResponse}.
     * - Validação posicional na lista Java ({@code get(0)} e {@code get(1)}) com AssertJ.
     */
    @Test
    @DisplayName("Should find all payments by payerId and return 200 OK")
    void getPaymentsByPayerId() throws Exception {

        // Arrange: usa o mesmo payerId para vincular os dois pagamentos ao mesmo pagador.
        UUID payerId = UUID.randomUUID();

        var firstPayment = Payment.builder()
                .payerId(payerId)
                .paymentSource(CREDIT_CARD)
                .amount(BigDecimal.valueOf(100.00))
                .status(PENDING)
                .build();

        var secondPayment = Payment.builder()
                .payerId(payerId)
                .paymentSource(PIX)
                .amount(BigDecimal.valueOf(200.00))
                .status(PENDING)
                .build();

        // Salva ambos os pagamentos no banco H2 em uma única chamada.
        paymentRepository.saveAll(List.of(firstPayment, secondPayment));

        // Act: chama o endpoint de busca por pagador, valida HTTP 200 OK e extrai o array JSON como String.
        var responseInJson = mockMvc.perform(get("/api/payments/payer/{payerId}", payerId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Converte o array JSON em uma List<PaymentResponse> tipada usando o TypeFactory do Jackson.
        List<PaymentResponse> listOfPaymentResponse = mapper.readValue(responseInJson,
                mapper.getTypeFactory().constructCollectionType(List.class, PaymentResponse.class)
        );

        // Assert: verifica o tamanho da lista e valida os atributos de cada pagamento retornado.
        assertThat(listOfPaymentResponse).hasSize(2);
        assertThat(listOfPaymentResponse.get(0).getId()).isNotNull();
        assertThat(listOfPaymentResponse.get(0).getPayerId()).isEqualTo(payerId);
        assertThat(listOfPaymentResponse.get(0).getPaymentSource()).isEqualTo(CREDIT_CARD);
        assertThat(listOfPaymentResponse.get(0).getAmount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(listOfPaymentResponse.get(0).getStatus()).isEqualTo(PENDING);
        assertThat(listOfPaymentResponse.get(1).getId()).isNotNull();
        assertThat(listOfPaymentResponse.get(1).getPayerId()).isEqualTo(payerId);
        assertThat(listOfPaymentResponse.get(1).getPaymentSource()).isEqualTo(PIX);
        assertThat(listOfPaymentResponse.get(1).getAmount()).isEqualTo(new BigDecimal("200.00"));
        assertThat(listOfPaymentResponse.get(1).getStatus()).isEqualTo(PENDING);
    }

    /**
     * Valida a atualização do status de um pagamento existente via {@code PUT /api/payments/{paymentId}}.
     *
     * Pontos de atenção para estudo:
     * - Apenas o campo {@code status} deve mudar (de {@code PENDING} para {@code PAID}); os demais dados
     *   ({@code id}, {@code payerId}, {@code paymentSource} e {@code amount}) devem permanecer inalterados.
     * - Uso de {@code isEqualByComparingTo(...)} do AssertJ para {@link BigDecimal}: diferente de {@code isEqualTo(...)},
     *   que exige a mesma escala decimal (ex: {@code 300.0} != {@code 300.00}), {@code isEqualByComparingTo} compara
     *   apenas o valor numérico ({@code compareTo == 0}), sendo a forma mais segura de comparar valores monetários.
     */
    @Test
    @DisplayName("Should update a payment and return 200 OK")
    void updatePayment() throws Exception {
        // Arrange: prepara o DTO de atualização com o novo status desejado (PAID).
        var paymentUpdateRequest = PaymentUpdateRequest.builder().status(PAID).build();

        // Salva um pagamento inicial com status PENDING para ser atualizado.
        var payment = Payment.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(CREDIT_CARD)
                .amount(BigDecimal.valueOf(300.00))
                .status(PENDING)
                .build();

        var savedPayment = paymentRepository.save(payment);

        // Act: envia PUT /api/payments/{id} com o JSON {"status": "PAID"} e captura a resposta.
        String responseInJson = mockMvc.perform(put("/api/payments/{paymentId}", savedPayment.getId())
                .contentType(APPLICATION_JSON)
                .content(mapper.writeValueAsString(paymentUpdateRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Converte o JSON atualizado em PaymentResponse.
        PaymentResponse updatePaymentResponse = mapper.readValue(responseInJson, PaymentResponse.class);

        // Assert: confirma que o status foi alterado para PAID e os demais atributos continuam intactos.
        assertThat(updatePaymentResponse.getId()).isEqualTo(savedPayment.getId());
        assertThat(updatePaymentResponse.getStatus()).isEqualTo(PAID);
        assertThat(updatePaymentResponse.getPayerId()).isEqualTo(savedPayment.getPayerId());
        assertThat(updatePaymentResponse.getPaymentSource()).isEqualTo(savedPayment.getPaymentSource());
        assertThat(updatePaymentResponse.getAmount()).isEqualByComparingTo(savedPayment.getAmount());
    }

    /**
     * Valida o comportamento de borda (edge case) de {@code GET /api/payments} quando não há registros no banco.
     *
     * Por que retornar HTTP {@code 200 OK} com array vazio ({@code []}) em vez de {@code 404 Not Found}?
     * Na convenção REST, uma consulta de coleção (lista) que não encontra itens não é um erro:
     * o recurso {@code /api/payments} existe, apenas está vazio no momento.
     * O {@code jsonPath("$", hasSize(0))} valida que a raiz do JSON é um array com 0 elementos.
     */
    @Test
    @DisplayName("Should return empty list when no payments exist")
    void getAllPayments_ShouldReturnEmptyList() throws Exception {
        // Como o @BeforeEach limpou o banco, a tabela está vazia; esperamos HTTP 200 e lista [].
        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    /**
     * Valida que {@code GET /api/payments} retorna HTTP {@code 200 OK} com todos os pagamentos cadastrados.
     *
     * Estratégia de validação utilizada neste teste: JSONPath GENÉRICO ({@code $[*]}) com Hamcrest Matchers.
     *
     * Diferença entre JSONPath Posicional e Genérico ao testar arrays JSON:
     * - Posicional ({@code $[0].amount}, {@code $[1].amount}): valida elementos em índices fixos. Pode ficar frágil
     *   caso o banco retorne os registros em uma ordem diferente.
     * - Genérico ({@code $[*].campo}): o curinga {@code [*]} extrai o campo de TODOS os elementos do array em uma lista,
     *   permitindo validações independentes de ordem com os matchers do Hamcrest:
     *   1. {@code jsonPath("$", hasSize(2))}: garante que o array raiz contém exatamente 2 pagamentos.
     *   2. {@code everyItem(notNullValue())}: garante que TODOS os elementos possuem {@code id} não nulo.
     *   3. {@code everyItem(is(...))}: ideal quando todos os itens compartilham o mesmo valor ({@code payerId}, {@code status}).
     *   4. {@code containsInAnyOrder(...)}: ideal quando há valores distintos ({@code paymentSource}, {@code amount})
     *      e queremos validar que todos estão presentes, sem depender da ordem no array JSON.
     */
    @Test
    @DisplayName("Should return all existing payments and 200 OK")
    void getAllPayments() throws Exception {
        // Arrange: cria e persiste dois pagamentos distintos para o mesmo pagador no banco H2.
        UUID payerId = UUID.randomUUID();

        var firstPayment = Payment.builder()
                .payerId(payerId)
                .paymentSource(CREDIT_CARD)
                .amount(new BigDecimal("100.00"))
                .status(PENDING)
                .build();

        var secondPayment = Payment.builder()
                .payerId(payerId)
                .paymentSource(PIX)
                .amount(new BigDecimal("200.00"))
                .status(PENDING)
                .build();

        paymentRepository.saveAll(List.of(firstPayment, secondPayment));

        // Act & Assert: busca todos os pagamentos e valida o array JSON de forma genérica (independente de ordem).
        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id", everyItem(notNullValue())))
                .andExpect(jsonPath("$[*].payerId", everyItem(is(payerId.toString()))))
                .andExpect(jsonPath("$[*].paymentSource", containsInAnyOrder(CREDIT_CARD.name(), PIX.name())))
                .andExpect(jsonPath("$[*].amount", containsInAnyOrder(100.00, 200.00)))
                .andExpect(jsonPath("$[*].status", everyItem(is(PENDING.name()))));
    }
}
