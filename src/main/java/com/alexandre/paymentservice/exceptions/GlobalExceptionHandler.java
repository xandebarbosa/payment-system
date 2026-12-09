package com.alexandre.paymentservice.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

// Importação estática do código HTTP 404 (NOT_FOUND) para deixar o código mais limpo.
import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * Manipulador Global de Exceções (Global Exception Handler) da aplicação.
 *
 * Para que serve esta classe?
 * Em vez de escrever blocos {@code try/catch} repetidos em todos os métodos do Controller,
 * o Spring permite centralizar o tratamento de erros em uma única classe anotada com {@code @ControllerAdvice}.
 * Sempre que qualquer Controller (ou Service chamado por ele) lançar uma exceção não tratada,
 * o Spring intercepta essa exceção e procura aqui um método {@code @ExceptionHandler} compatível
 * para transformá-la em uma resposta HTTP amigável, padronizada e com o status HTTP correto.
 *
 * Anotação:
 * - {@code @ControllerAdvice}: Componente especializado do Spring MVC (baseado em AOP - Programação Orientada
 *   a Aspectos) que aplica tratamentos globais de exceções a todos os Controllers da aplicação.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Intercepta erros de validação disparados pela anotação {@code @Valid} nos Controllers
     * (por exemplo, quando {@code amount} é negativo ou {@code payerId} é nulo no {@code PaymentRequest}).
     *
     * Passo a passo:
     * 1. Cria um mapa ({@code Map<String, String>}) para associar "nomeDoCampo" -> "mensagemDeErro".
     * 2. Acessa {@code ex.getBindingResult().getFieldErrors()}, que contém a lista de todos os campos
     *    que falharam na validação do Bean Validation.
     * 3. Percorre cada erro com {@code forEach} e adiciona no mapa a chave (nome do campo, ex: {@code "amount"})
     *    e o valor (mensagem definida na anotação, ex: {@code "Amount must be positive"}).
     * 4. Retorna um {@link ResponseEntity} com status HTTP {@code 400 Bad Request} e o mapa como corpo JSON.
     *    Exemplo de resposta JSON: {@code {"amount": "Amount must be positive", "payerId": "Payer ID is required"}}.
     *
     * @param ex Exceção lançada automaticamente pelo Spring quando {@code @Valid} falha.
     * @return Resposta HTTP 400 contendo um JSON com cada campo inválido e sua respectiva mensagem.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Mapa que armazenará pares: chave = nome do campo inválido, valor = mensagem de erro da validação.
        Map<String, String> errors = new HashMap<>();
        // Itera sobre todos os erros de campo encontrados na requisição e popula o mapa.
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        // Constrói e retorna a resposta HTTP 400 (Bad Request) com o mapa convertido em JSON no corpo.
        return ResponseEntity.badRequest().body(errors);
    }

    /**
     * Intercepta a exceção {@link PaymentNotFoundException}, lançada quando um pagamento
     * pesquisado ou atualizado pelo ID não existe no banco de dados.
     *
     * Passo a passo:
     * 1. Define o status HTTP como {@code 404 Not Found} (recurso não encontrado).
     * 2. Coloca a mensagem da exceção (ex: {@code "Payment not found with ID: 99"}) diretamente no corpo da resposta.
     *
     * @param ex Exceção personalizada lançada pelo {@code PaymentService}.
     * @return Resposta HTTP 404 com a mensagem de erro em texto no corpo.
     */
    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<String> handlePaymentNotFound(PaymentNotFoundException ex) {
        // Retorna status HTTP 404 (NOT_FOUND) e a mensagem descritiva da exceção.
        return ResponseEntity.status(NOT_FOUND).body(ex.getMessage());
    }

    /**
     * Intercepta a exceção {@link PaymentLimitException}, lançada quando:
     * - O valor acumulado de pagamentos do pagador no dia ultrapassa o limite máximo (2000.00), ou
     * - O valor enviado ao validador é menor ou igual a zero.
     *
     * Passo a passo:
     * 1. Cria um mapa JSON simples com a chave {@code "message"} e o texto da exceção.
     * 2. Retorna status HTTP {@code 400 Bad Request} com o JSON no corpo.
     *    Exemplo de resposta JSON: {@code {"message": "Daily payment limit exceeded for source: PIX"}}.
     *
     * @param ex Exceção de regra de negócio de limite de pagamento.
     * @return Resposta HTTP 400 contendo um objeto JSON com a chave {@code "message"}.
     */
    @ExceptionHandler(PaymentLimitException.class)
    public ResponseEntity<Map<String, String>> handlePaymentLimitException(PaymentLimitException ex) {
        // Cria o corpo da resposta como um Map para que o Jackson serialize em um objeto JSON {"message": "..."}.
        Map<String, String> body = new HashMap<>();
        // Insere a mensagem descritiva do erro na chave "message".
        body.put("message", ex.getMessage());
        // Retorna HTTP 400 (Bad Request) com o JSON no corpo.
        return ResponseEntity.badRequest().body(body);
    }
}
