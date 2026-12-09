package com.alexandre.paymentservice.controller;

import com.alexandre.paymentservice.dto.PaymentRequest;
import com.alexandre.paymentservice.dto.PaymentResponse;
import com.alexandre.paymentservice.dto.PaymentUpdateRequest;
import com.alexandre.paymentservice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Camada de Controle REST (Controller) responsável por expor os endpoints HTTP de pagamentos.
 *
 * Papel na arquitetura em camadas (Controller -> Service -> Repository):
 * - Recebe as requisições HTTP (GET, POST, PUT) enviadas pelos clientes (Postman, Swagger, frontend, outros serviços).
 * - Converte automaticamente o JSON da requisição em objetos Java (DTOs) e vice-versa (via Jackson).
 * - Aciona a validação dos dados de entrada ({@code @Valid}).
 * - Delega toda a regra de negócio para a camada de serviço ({@link PaymentService}) — um bom Controller
 *   deve ser "magro" (não conter regras de negócio nem acesso direto ao banco de dados).
 *
 * Anotações da classe:
 * - {@code @RestController}: Combina {@code @Controller} + {@code @ResponseBody}. Indica que esta classe
 *   responde a requisições HTTP e que o retorno de cada método será serializado diretamente no corpo da
 *   resposta HTTP (em formato JSON, por padrão), e não como nome de página HTML.
 * - {@code @RequestMapping("/api/payments")}: Define o caminho (prefixo de URL) base para todos os
 *   endpoints desta classe. Ex: {@code http://localhost:8080/api/payments}.
 * - {@code @RequiredArgsConstructor} (Lombok): Gera automaticamente em tempo de compilação um construtor
 *   contendo todos os atributos {@code final} (neste caso, {@code paymentService}). O Spring utiliza esse
 *   construtor gerado para fazer a Injeção de Dependência automaticamente.
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    /**
     * Referência para a camada de serviço que contém as regras de negócio de pagamento.
     * Sendo {@code final}, é obrigatoriamente inicializada pelo construtor gerado pelo {@code @RequiredArgsConstructor}.
     */
    private final PaymentService paymentService;

    /**
     * Endpoint para criar um novo pagamento.
     *
     * Mapeamento HTTP: {@code POST /api/payments}
     *
     * Anotações:
     * - {@code @PostMapping}: Mapeia requisições HTTP POST para a URL base {@code /api/payments}.
     *   Na convenção REST, POST é usado para criar novos recursos.
     * - {@code @ResponseStatus(HttpStatus.CREATED)}: Define que, em caso de sucesso, o código HTTP
     *   retornado será {@code 201 Created} (em vez do padrão {@code 200 OK}).
     * - {@code @Valid}: Dispara automaticamente as regras de Bean Validation ({@code @NotNull}, {@code @Positive}, etc.)
     *   definidas na classe {@link PaymentRequest}. Se houver erro, lança {@code MethodArgumentNotValidException},
     *   que é interceptada pelo {@code GlobalExceptionHandler} e retorna HTTP {@code 400 Bad Request}.
     * - {@code @RequestBody}: Informa ao Spring para ler o corpo JSON da requisição HTTP e convertê-lo
     *   (desserializá-lo) em um objeto {@link PaymentRequest}.
     *
     * @param paymentRequest DTO contendo payerId, paymentSource e amount enviados no corpo JSON.
     * @return {@link PaymentResponse} com os dados do pagamento recém-criado (incluindo ID e status PENDING).
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        // Delega a validação de limite diário e a criação do pagamento para o PaymentService.
        return paymentService.createPayment(paymentRequest);
    }

    /**
     * Endpoint para buscar um pagamento específico pelo seu ID.
     *
     * Mapeamento HTTP: {@code GET /api/payments/{paymentId}}
     * Exemplo de chamada: {@code GET /api/payments/1}
     *
     * Anotações:
     * - {@code @GetMapping("/{paymentId}")}: Mapeia requisições GET com uma variável de caminho ({@code paymentId}).
     * - {@code @PathVariable}: Extrai o valor de {@code {paymentId}} da URL e converte automaticamente para {@code Long}.
     *
     * Retornos possíveis:
     * - {@code 200 OK} com o JSON do pagamento, se encontrado.
     * - {@code 404 Not Found}, se o ID não existir (exceção {@code PaymentNotFoundException} tratada no GlobalExceptionHandler).
     *
     * @param paymentId Identificador único do pagamento extraído da URL.
     * @return {@link PaymentResponse} correspondente ao pagamento encontrado.
     */
    @GetMapping("/{paymentId}")
    public PaymentResponse getPayment(@PathVariable Long paymentId) {
        // Solicita ao serviço a busca do pagamento por ID.
        return paymentService.getPaymentById(paymentId);
    }

    /**
     * Endpoint para listar todos os pagamentos cadastrados no sistema.
     *
     * Mapeamento HTTP: {@code GET /api/payments}
     * Status HTTP de retorno: {@code 200 OK} (padrão do Spring quando não há {@code @ResponseStatus}).
     *
     * @return Lista de {@link PaymentResponse} serializada como um array JSON (ou {@code []} se vazio).
     */
    @GetMapping
    public List<PaymentResponse> getAllPayments() {
        // Retorna todos os pagamentos cadastrados convertidos em DTOs de resposta.
        return paymentService.getAllPayments();
    }

    /**
     * Endpoint para listar todos os pagamentos pertencentes a um pagador específico.
     *
     * Mapeamento HTTP: {@code GET /api/payments/payer/{payerId}}
     * Exemplo de chamada: {@code GET /api/payments/payer/550e8400-e29b-41d4-a716-446655440000}
     *
     * Anotações:
     * - {@code @PathVariable UUID payerId}: O Spring converte automaticamente a String da URL em um objeto {@link UUID}.
     *   Caso o formato do UUID na URL seja inválido, o Spring retorna HTTP {@code 400 Bad Request}.
     *
     * @param payerId Identificador único (UUID) do pagador.
     * @return Lista de {@link PaymentResponse} associados ao pagador informado.
     */
    @GetMapping("/payer/{payerId}")
    public List<PaymentResponse> getPaymentsByPayer(@PathVariable UUID payerId) {
        // Busca no serviço todos os pagamentos vinculados ao UUID do pagador.
        return paymentService.getPaymentsByPayerId(payerId);
    }

    /**
     * Endpoint para atualizar o status de um pagamento existente.
     *
     * Mapeamento HTTP: {@code PUT /api/payments/{paymentId}}
     * Exemplo de chamada: {@code PUT /api/payments/1} com corpo {@code {"status": "PAID"}}
     *
     * Anotações:
     * - {@code @PutMapping("/{paymentId}")}: Mapeia requisições HTTP PUT usadas para atualização de recursos.
     * - {@code @PathVariable Long paymentId}: Extrai o ID do pagamento a ser atualizado diretamente da URL.
     * - {@code @Valid @RequestBody PaymentUpdateRequest}: Desserializa o corpo JSON e valida se o campo
     *   {@code status} foi enviado corretamente (não nulo e valor válido do enum {@code PaymentStatus}).
     *
     * @param paymentId     ID do pagamento que será atualizado.
     * @param updateRequest DTO contendo o novo status do pagamento.
     * @return {@link PaymentResponse} com os dados do pagamento já atualizado.
     */
    @PutMapping("/{paymentId}")
    public PaymentResponse updatePayment(
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentUpdateRequest updateRequest) {
        // Delega a busca, alteração do status e persistência para a camada de serviço.
        return paymentService.updatePayment(paymentId, updateRequest);
    }
}
