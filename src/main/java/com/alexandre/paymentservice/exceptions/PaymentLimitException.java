package com.alexandre.paymentservice.exceptions;

import jakarta.validation.ValidationException;

/**
 * Exceção personalizada (de domínio / regra de negócio) lançada quando uma regra de limite
 * de pagamento é violada — por exemplo, quando o valor do pagamento é menor/igual a zero ou
 * quando a soma dos pagamentos do pagador no dia ultrapassa o teto de 2000.00.
 *
 * Por que estender {@link ValidationException} (que por sua vez estende {@link RuntimeException})?
 * 1. Representa semanticamente um erro de validação de regra de negócio, sendo compatível com
 *    verificações que esperam {@link ValidationException} ou {@link PaymentLimitException}.
 * 2. Como é uma exceção não verificada (unchecked), integra-se com {@code @Transactional} do Spring
 *    para realizar rollback automático da transação no banco de dados.
 * 3. É capturada automaticamente pelo {@link GlobalExceptionHandler} para retornar HTTP 400 (Bad Request).
 */
public class PaymentLimitException extends ValidationException {

    /**
     * Construtor que recebe a mensagem explicativa do motivo da violação de limite.
     *
     * @param message Descrição legível do erro, repassada para a superclasse {@link ValidationException}
     *                via {@code super(message)} para ficar disponível em {@code getMessage()}.
     */
    public PaymentLimitException(String message) {
        // Repassa a mensagem de erro para o construtor da classe pai (ValidationException).
        super(message);
    }
}
