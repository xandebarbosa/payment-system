package com.alexandre.paymentservice.validator;

import com.alexandre.paymentservice.exceptions.PaymentLimitException;

import java.math.BigDecimal;

/**
 * Classe validadora (regra de negócio pura / isolada) responsável por verificar se um valor monetário
 * está dentro dos limites permitidos pelo sistema de pagamentos.
 *
 * Por que separar esta validação em uma classe própria sem dependências do Spring ou Banco de Dados?
 * - Princípio da Responsabilidade Única (SRP - SOLID): isola a regra matemática do limite.
 * - Excelente para Testes Unitários puros (JUnit): você consegue testar facilmente valores de borda
 *   (ex: {@code null}, {@code -1}, {@code 0}, {@code 0.01}, {@code 2000.00}, {@code 2000.01})
 *   de forma instantânea, sem precisar subir o Spring nem criar mocks!
 */
public class PaymentLimitValidator {

    /**
     * Limite máximo permitido (R$ 2.000,00) para o valor acumulado de pagamentos.
     *
     * Por que {@code new BigDecimal("2000.00")} passando uma String?
     * Instanciar {@link BigDecimal} a partir de uma {@code String} é a forma recomendada em Java,
     * pois garante representação decimal exata (incluindo as 2 casas decimais), sem passar pela
     * imprecisão binária de um {@code double}.
     *
     * Modificadores:
     * - {@code private}: Encapsulada dentro desta classe.
     * - {@code static}: Pertence à classe (existe apenas uma instância na memória).
     * - {@code final}: Constante — seu valor não pode ser alterado após a inicialização.
     */
    private static final BigDecimal MAX_LIMIT = new BigDecimal("2000.00");

    /**
     * Verifica se o valor informado ({@code amount}) é válido e está dentro do limite máximo ({@code 2000.00}).
     *
     * Como funciona o método {@code compareTo()} da classe {@link BigDecimal}?
     * - {@code a.compareTo(b) < 0}  significa {@code a < b}
     * - {@code a.compareTo(b) == 0} significa {@code a == b} (ignora diferenças de escala, ex: 2000 == 2000.00)
     * - {@code a.compareTo(b) > 0}  significa {@code a > b}
     *
     * Passo a passo da validação (Análise de Valor Limite / Particionamento de Equivalência):
     * 1. Se {@code amount} for {@code null}: retorna {@code false} (fora do limite / inválido).
     * 2. Se {@code amount <= 0} (zero ou negativo): lança {@link PaymentLimitException}
     *    com a mensagem {@code "Amount must be greater than zero"}.
     * 3. Se {@code 0 < amount <= 2000.00}: retorna {@code true} (dentro do limite permitido).
     * 4. Se {@code amount > 2000.00}: retorna {@code false} (limite excedido).
     *
     * @param amount Valor monetário (ou soma acumulada diária) a ser validado.
     * @return {@code true} se o valor for maior que zero e menor ou igual a 2000.00; {@code false} se nulo ou maior que 2000.00.
     * @throws PaymentLimitException se o valor for menor ou igual a zero.
     */
    public static boolean isWithinLimit(BigDecimal amount) {
        // Passo 1: Se nenhum valor foi informado (nulo), considera inválido e retorna false.
        if (amount == null) return false;

        // Passo 2: Compara o valor com ZERO. Se for menor ou igual a 0, lança exceção de regra de negócio.
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentLimitException("Amount must be greater than zero");
        }

        // Passo 3 e 4: Retorna true se amount <= 2000.00 (valor de borda 2000.00 é ACEITO); caso contrário, false.
        return amount.compareTo(MAX_LIMIT) <= 0;
    }
}
