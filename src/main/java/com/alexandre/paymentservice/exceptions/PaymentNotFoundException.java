package com.alexandre.paymentservice.exceptions;

/**
 * Exceção personalizada (de domínio) lançada quando uma operação tenta buscar ou atualizar
 * um pagamento cujo {@code id} não existe no banco de dados.
 *
 * Estende {@link RuntimeException} (exceção unchecked), permitindo que seja lançada dentro de
 * expressões lambda (como {@code Optional.orElseThrow(...)}) sem necessidade de {@code throws}
 * na assinatura dos métodos, e aciona rollback automático em métodos {@code @Transactional}.
 *
 * Quando lançada, é capturada pelo método {@code handlePaymentNotFound} do
 * {@link GlobalExceptionHandler}, que converte o erro em uma resposta HTTP {@code 404 Not Found}.
 */
public class PaymentNotFoundException extends RuntimeException {

    /**
     * Construtor que recebe a mensagem detalhando qual pagamento não foi encontrado.
     *
     * @param message Mensagem de erro (ex: {@code "Payment not found with ID: 42"}).
     */
    public PaymentNotFoundException(String message) {
        // Repassa a mensagem para a superclasse RuntimeException para ser recuperada via ex.getMessage().
        super(message);
    }
}
