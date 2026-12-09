package com.alexandre.paymentservice.model.enums;

/**
 * Enumeração (Enum) que define os meios / origens de pagamento aceitos pelo sistema.
 *
 * Por que usar um {@code enum} em vez de uma {@code String} livre?
 * - Segurança de tipos (Type Safety): impede valores inválidos ou erros de digitação (ex: "pix", "PIXX").
 * - O Jackson (JSON) valida automaticamente que o cliente enviou exatamente uma dessas constantes.
 * - Na entidade {@code Payment}, este enum é anotado com {@code @Enumerated(EnumType.STRING)},
 *   fazendo com que o texto ("PIX", "DEBIT_CARD", "CREDIT_CARD") seja salvo no banco de dados
 *   em vez de um número de índice (0, 1, 2), tornando os dados muito mais legíveis e seguros contra reordenação.
 */
public enum PaymentSource {
    /** Pagamento realizado via cartão de débito. */
    DEBIT_CARD,
    /** Pagamento realizado via cartão de crédito. */
    CREDIT_CARD,
    /** Pagamento instantâneo brasileiro (PIX). */
    PIX
}
