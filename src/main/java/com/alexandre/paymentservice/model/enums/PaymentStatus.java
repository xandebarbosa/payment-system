package com.alexandre.paymentservice.model.enums;

/**
 * Enumeração (Enum) que representa os possíveis estados (status) no ciclo de vida de um pagamento.
 *
 * Fluxo típico no sistema:
 * 1. Todo pagamento recém-criado via {@code POST /api/payments} nasce com status {@code PENDING}.
 * 2. Posteriormente, via {@code PUT /api/payments/{paymentId}}, seu status pode ser atualizado
 *    para {@code PAID} (confirmado/pago) ou {@code FRAUD} (sinalizado como fraude).
 *
 * Na entidade {@code Payment}, também é persistido como texto ({@code @Enumerated(EnumType.STRING)}).
 */
public enum PaymentStatus {
        /** Pagamento criado e aguardando processamento/confirmação (status inicial padrão). */
        PENDING,
        /** Pagamento processado e confirmado com sucesso. */
        PAID,
        /** Pagamento identificado como suspeito ou fraudulento. */
        FRAUD
}
