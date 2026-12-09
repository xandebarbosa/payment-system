package com.alexandre.paymentservice.dto;

import com.alexandre.paymentservice.model.enums.PaymentSource;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;
// Nota de estudo: este import (lombok.NonNull) não está sendo usado nesta classe;
// as validações reais dos campos abaixo usam jakarta.validation.constraints.NotNull (Bean Validation).
import lombok.NonNull;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO (Data Transfer Object) de ENTRADA utilizado na criação de um novo pagamento ({@code POST /api/payments}).
 *
 * Por que usar DTO em vez da entidade {@code Payment} diretamente no Controller?
 * 1. Segurança: impede que o cliente envie campos que não deveria controlar (como {@code id}, {@code status}
 *    ou {@code createdAt} — evita ataques de "Mass Assignment").
 * 2. Desacoplamento: permite evoluir o contrato da API (JSON) sem precisar alterar a estrutura da tabela do banco.
 * 3. Validação específica: as regras de validação de entrada ficam concentradas apenas nos dados que o cliente envia.
 *
 * Exemplo de JSON esperado na requisição:
 * <pre>
 * {
 *   "payerId": "550e8400-e29b-41d4-a716-446655440000",
 *   "paymentSource": "PIX",
 *   "amount": 150.00
 * }
 * </pre>
 *
 * Anotações do Lombok:
 * - {@code @Builder}: Gera o padrão Builder ({@code PaymentRequest.builder().payerId(...).build()}),
 *   facilitando muito a criação de objetos em testes automatizados e código limpo.
 * - {@code @Data}: Gera automaticamente getters, setters, {@code equals()}, {@code hashCode()},
 *   {@code toString()} e um construtor para campos {@code final}/{@code @NonNull}.
 */
@Builder
@Data
public class PaymentRequest {

    /**
     * Identificador único universal (UUID) do pagador que está realizando o pagamento.
     *
     * Validação:
     * - {@code @NotNull}: Garante que o campo não pode ser nulo/omitido no JSON.
     *   Caso falhe, a mensagem {@code "Payer ID is required"} é retornada pelo {@code GlobalExceptionHandler}.
     */
    @NotNull(message = "Payer ID is required")
    private UUID payerId;

    /**
     * Meio/origem do pagamento (ex: {@code PIX}, {@code DEBIT_CARD}, {@code CREDIT_CARD}).
     * O Jackson converte automaticamente a String do JSON para a constante correspondente do enum {@link PaymentSource}.
     *
     * Validação:
     * - {@code @NotNull}: Campo obrigatório; se ausente ou nulo, retorna {@code "Payment source is required"}.
     */
    @NotNull(message = "Payment source is required")
    private PaymentSource paymentSource;

    /**
     * Valor monetário do pagamento.
     *
     * Por que {@link BigDecimal} em vez de {@code double} ou {@code float}?
     * Tipos de ponto flutuante binário ({@code double}/{@code float}) sofrem erros de arredondamento
     * (ex: {@code 0.1 + 0.2 = 0.30000000000000004}). Em sistemas financeiros/pagamentos,
     * {@link BigDecimal} é obrigatório para garantir precisão decimal exata.
     *
     * Validações:
     * - {@code @NotNull}: O valor não pode ser nulo.
     * - {@code @Positive}: O valor deve ser estritamente maior que zero ({@code > 0}); zero e negativos são rejeitados.
     */
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
}
