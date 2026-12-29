package com.alexandre.paymentservice.dto;

import com.alexandre.paymentservice.model.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) de ENTRADA utilizado exclusivamente para atualizar o status
 * de um pagamento existente através do endpoint {@code PUT /api/payments/{paymentId}}.
 *
 * Por que criar um DTO separado apenas com {@code status}?
 * Porque a regra de negócio deste sistema só permite alterar o status do pagamento após criado
 * (não permite alterar o valor, pagador ou origem). Restringir o DTO apenas ao campo {@code status}
 * torna o contrato da API explícito, seguro e fácil de validar.
 *
 * Exemplo de JSON esperado:
 * <pre>
 * {
 *   "status": "PAID"
 * }
 * </pre>
 *
 * Anotações do Lombok:
 * - {@code @Builder}: Gera o padrão Builder para facilitar a instanciação (especialmente em testes).
 * - {@code @Data}: Gera getters, setters, {@code equals()}, {@code hashCode()} e {@code toString()}.
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentUpdateRequest {

    /**
     * Novo status desejado para o pagamento (valores aceitos: {@code PENDING}, {@code PAID} ou {@code FRAUD}).
     *
     * Validação:
     * - {@code @NotNull}: Garante que o campo status não pode ser omitido nem nulo na requisição;
     *   caso contrário, retorna HTTP 400 com a mensagem {@code "Status is required"}.
     */
    @NotNull(message = "Status is required")
    private PaymentStatus status;
}
