package com.alexandre.paymentservice.dto;

import com.alexandre.paymentservice.model.enums.PaymentSource;
import com.alexandre.paymentservice.model.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO (Data Transfer Object) de SAÍDA retornado pelos endpoints da API ao cliente.
 *
 * Representa os dados públicos de um pagamento depois de salvo ou consultado no banco de dados.
 * A conversão da entidade JPA {@code Payment} para este DTO é feita usando a biblioteca
 * {@code ModelMapper} dentro do {@code PaymentService}, copiando automaticamente os campos
 * que possuem o mesmo nome e tipo compatível.
 *
 * Anotações do Lombok:
 * - {@code @Data}: Gera getters, setters, {@code equals()}, {@code hashCode()} e {@code toString()}.
 *   Os getters são usados pelo Jackson para serializar o objeto em JSON; os setters são usados pelo ModelMapper.
 * - {@code @Builder}: Permite construir instâncias de forma legível usando {@code PaymentResponse.builder()...build()}.
 * - {@code @NoArgsConstructor}: Gera um construtor vazio (sem argumentos). É ESSENCIAL para que bibliotecas
 *   como o {@code ModelMapper} e o {@code Jackson} consigam instanciar a classe via reflexão antes de preencher os campos.
 * - {@code @AllArgsConstructor}: Gera um construtor com todos os atributos (também necessário para que {@code @Builder}
 *   funcione em conjunto com {@code @NoArgsConstructor}).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    /** Identificador único (chave primária) do pagamento gerado pelo banco de dados. */
    private Long id;

    /** Identificador único (UUID) do pagador dono deste pagamento. */
    private UUID payerId;

    /** Meio de pagamento utilizado (DEBIT_CARD, CREDIT_CARD ou PIX). */
    private PaymentSource paymentSource;

    /** Valor monetário do pagamento com precisão decimal exata. */
    private BigDecimal amount;

    /** Status atual do pagamento no ciclo de vida (PENDING, PAID ou FRAUD). */
    private PaymentStatus status;
}
