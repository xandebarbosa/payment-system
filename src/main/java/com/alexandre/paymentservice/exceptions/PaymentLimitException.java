package com.alexandre.paymentservice.exceptions;

/**
 * Exceção personalizada (de domínio / regra de negócio) lançada quando uma regra de limite
 * de pagamento é violada — por exemplo, quando o valor do pagamento é menor/igual a zero ou
 * quando a soma dos pagamentos do pagador no dia ultrapassa o teto de 2000.00.
 *
 * Por que estender {@link RuntimeException} (exceção não verificada / unchecked)?
 * 1. Não obriga todos os métodos da cadeia de chamada a declararem {@code throws PaymentLimitException}.
 * 2. Integra-se perfeitamente com {@code @Transactional} do Spring: por padrão, o Spring realiza
 *    rollback automático da transação no banco de dados quando uma {@code RuntimeException} é lançada.
 * 3. É capturada automaticamente pelo {@link GlobalExceptionHandler} para retornar HTTP 400 (Bad Request).
 */
public class PaymentLimitException extends RuntimeException{

    /**
     * Construtor que recebe a mensagem explicativa do motivo da violação de limite.
     *
     * @param message Descrição legível do erro, repassada para a superclasse {@link RuntimeException}
     *                via {@code super(message)} para ficar disponível em {@code getMessage()}.
     */
    public PaymentLimitException(String message) {
        // Repassa a mensagem de erro para o construtor da classe pai (RuntimeException).
        super(message);
    }
}
