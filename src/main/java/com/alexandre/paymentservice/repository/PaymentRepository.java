package com.alexandre.paymentservice.repository;

import com.alexandre.paymentservice.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Interface de Repositório (Camada de Acesso a Dados / Persistência) para a entidade {@link Payment}.
 *
 * Como funciona o Spring Data JPA aqui?
 * Você declara apenas uma INTERFACE (não precisa escrever nenhuma classe de implementação!).
 * Em tempo de execução, o Spring Data JPA gera automaticamente uma classe proxy que implementa
 * esta interface e todos os seus métodos SQL/JPQL.
 *
 * Ao estender {@code JpaRepository<Payment, Long>}:
 * - {@code Payment}: É o tipo da entidade JPA gerenciada por este repositório.
 * - {@code Long}: É o tipo da chave primária ({@code @Id}) da entidade {@link Payment}.
 *
 * Herda automaticamente dezenas de operações CRUD prontas para uso, como:
 * {@code save()}, {@code findById()}, {@code findAll()}, {@code deleteById()}, {@code count()}, etc.
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Calcula a soma total ({@code SUM}) dos valores de todos os pagamentos feitos por um pagador
     * específico dentro de um intervalo de data e hora ({@code start <= createdAt < end}).
     *
     * Explicação detalhada da consulta JPQL (Java Persistence Query Language):
     * - Diferente do SQL puro (que usa nomes de tabelas e colunas), o JPQL usa o nome da CLASSE Java
     *   ({@code Payment}) e os nomes dos ATRIBUTOS Java ({@code p.amount}, {@code p.payerId}, {@code p.createdAt}).
     * - {@code SUM(p.amount)}: Soma a coluna de valor de todos os registros que atendem ao {@code WHERE}.
     * - {@code COALESCE(SUM(p.amount), 0)}: Se o pagador ainda não tiver nenhum pagamento no dia,
     *   o {@code SUM} retornaria {@code NULL}; a função {@code COALESCE} substitui {@code NULL} por {@code 0},
     *   evitando {@code NullPointerException} na camada de serviço.
     * - {@code p.createdAt >= :start AND p.createdAt < :end}: Intervalo semi-aberto {@code [inícioDoDia, inícioDoDiaSeguinte)}.
     *   Exemplo: de {@code 2026-12-09T00:00:00} (inclusivo) até {@code 2026-12-10T00:00:00} (exclusivo),
     *   capturando com precisão todos os pagamentos do dia, inclusive nos últimos milissegundos (23:59:59.999999).
     * - {@code @Param("...")}: Liga cada parâmetro do método Java ao respectivo parâmetro nomeado ({@code :payerId},
     *   {@code :start}, {@code :end}) da consulta JPQL, prevenindo ataques de SQL Injection.
     *
     * @param payerId UUID do pagador cujos pagamentos serão somados.
     * @param start   Data/hora inicial do intervalo (inclusiva — ex: 00:00:00 do dia atual).
     * @param end     Data/hora final do intervalo (exclusiva — ex: 00:00:00 do dia seguinte).
     * @return Soma total dos pagamentos encontrados no intervalo, ou {@code 0} se não houver registros.
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.payerId = :payerId AND " +
            "p.createdAt >= :start AND p.createdAt < :end")
    BigDecimal sumPaymentsByPayerIdAndDate(@Param("payerId") UUID payerId,
                                           @Param("start") LocalDateTime start,
                                           @Param("end") LocalDateTime end);

    /**
     * Busca todos os pagamentos associados a um determinado pagador.
     *
     * Como funciona sem {@code @Query}?
     * Este é um recurso do Spring Data JPA chamado "Derived Query Method" (Consulta Derivada pelo Nome do Método).
     * O Spring analisa o nome {@code findAllByPayerId}:
     * - {@code findAll}: gera um {@code SELECT} retornando uma lista de {@link Payment}.
     * - {@code ByPayerId}: gera automaticamente a cláusula {@code WHERE p.payerId = ?1}.
     *
     * @param payerId Identificador único (UUID) do pagador.
     * @return Lista contendo todos os {@link Payment} do pagador (ou lista vazia se não houver nenhum).
     */
    List<Payment> findAllByPayerId(UUID payerId);
}
