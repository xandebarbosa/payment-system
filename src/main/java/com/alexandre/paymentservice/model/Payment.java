package com.alexandre.paymentservice.model;

import com.alexandre.paymentservice.model.enums.PaymentSource;
import com.alexandre.paymentservice.model.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA (Modelo de Domínio) que representa um Pagamento armazenado no banco de dados.
 *
 * Cada instância desta classe corresponde a uma linha na tabela {@code payments} do banco de dados
 * (neste projeto, o banco em memória H2, gerenciado pelo Hibernate/JPA).
 *
 * Anotações do Lombok:
 * - {@code @Getter} e {@code @Setter}: Geram automaticamente todos os métodos {@code getXxx()} e {@code setXxx()}.
 *   Nota de boas práticas: Em entidades JPA, costuma-se preferir {@code @Getter/@Setter} separados em vez de
 *   {@code @Data}, porque o {@code @Data} gera {@code equals/hashCode/toString} que podem causar problemas de
 *   desempenho ou loops infinitos em relacionamentos JPA.
 * - {@code @Builder}: Permite criar objetos com sintaxe fluente: {@code Payment.builder().amount(...).build()}.
 * - {@code @NoArgsConstructor}: Gera construtor sem parâmetros — OBRIGATÓRIO pela especificação JPA/Hibernate
 *   para que o framework consiga instanciar a entidade ao ler dados do banco.
 * - {@code @AllArgsConstructor}: Gera construtor com todos os campos (necessário para o {@code @Builder}
 *   funcionar junto com {@code @NoArgsConstructor}).
 *
 * Anotações do JPA (Jakarta Persistence):
 * - {@code @Entity}: Marca esta classe como uma entidade persistente mapeada para o banco relacional.
 * - {@code @Table(name = "payments")}: Define explicitamente o nome da tabela no banco como {@code payments}
 *   (sem isso, o JPA usaria o nome da classe, {@code payment}).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payments")
public class Payment {

    /**
     * Chave primária (Primary Key) da tabela {@code payments}.
     *
     * Anotações:
     * - {@code @Id}: Marca este campo como a chave primária única da entidade.
     * - {@code @GeneratedValue(strategy = GenerationType.AUTO)}: Instrui o provedor JPA (Hibernate)
     *   a escolher automaticamente a estratégia mais adequada de geração de ID para o banco configurado
     *   (no H2, geralmente cria uma sequence automática).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * Identificador único universal (UUID) do pagador responsável por este pagamento.
     *
     * - {@code @Column(nullable = false)}: Cria a restrição {@code NOT NULL} na coluna do banco de dados,
     *   impedindo que um pagamento seja salvo sem um pagador associado.
     */
    @Column(nullable = false)
    private UUID payerId;

    /**
     * Origem/meio utilizado no pagamento (DEBIT_CARD, CREDIT_CARD ou PIX).
     *
     * - {@code @Enumerated(EnumType.STRING)}: Grava o NOME da constante do enum no banco (ex: "PIX")
     *   em vez da posição numérica ({@code EnumType.ORDINAL}, que gravaria 0, 1, 2 e quebraria se a ordem mudasse).
     * - {@code @Column(nullable = false)}: Coluna obrigatória ({@code NOT NULL}).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentSource paymentSource;

    /**
     * Valor monetário do pagamento, representado com {@link BigDecimal} para precisão financeira exata.
     *
     * - {@code @Column(nullable = false)}: Valor obrigatório no banco de dados.
     */
    @Column(nullable = false)
    private BigDecimal amount;

    /**
     * Status atual do pagamento (PENDING, PAID ou FRAUD).
     *
     * - {@code @Enumerated(EnumType.STRING)}: Persiste o texto do status no banco de dados.
     * - {@code @Column(nullable = false)}: Status obrigatório no banco de dados.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    /**
     * Data e hora exatas em que o pagamento foi criado/inserido no banco de dados.
     * Este campo é fundamental para a regra de negócio de limite diário ({@code sumPaymentsByPayerIdAndDate}).
     *
     * - {@code nullable = false}: Não pode ser nulo no banco.
     * - {@code updatable = false}: Garante que o Hibernate NUNCA inclua esta coluna em comandos {@code UPDATE},
     *   preservando a data de criação original mesmo quando o status do pagamento é alterado posteriormente.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Método de callback de ciclo de vida do JPA ({@code @PrePersist}).
     *
     * Como funciona?
     * Sempre que {@code paymentRepository.save(payment)} for chamado para INSERIR um novo registro
     * (antes do comando SQL {@code INSERT} ser enviado ao banco), o Hibernate executa este método
     * automaticamente, preenchendo {@code createdAt} com a data e hora atual do sistema ({@code LocalDateTime.now()}).
     * Assim, o código do Service não precisa lembrar de setar {@code createdAt} manualmente toda vez.
     */
    @PrePersist
    public void onCreate() {
        // Define automaticamente o instante da criação do registro antes de persistir no banco.
        this.createdAt = LocalDateTime.now();
    }
}
