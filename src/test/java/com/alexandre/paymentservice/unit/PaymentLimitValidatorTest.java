package com.alexandre.paymentservice.unit;

import com.alexandre.paymentservice.exceptions.PaymentLimitException;
import com.alexandre.paymentservice.validator.PaymentLimitValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class PaymentLimitValidatorTest {

    @Test
    void shouldAcceptAmountBelowTheLimit() {

        // arrange
        BigDecimal amount = new BigDecimal("500.00");

        // act
        boolean isLimitExceeded = PaymentLimitValidator.isWithinLimit(amount);

        // assert
        assertThat(isLimitExceeded).isTrue();
    }

    @Test
    void shouldNotAcceptAmountGreaterThanLimit() {

        // arrange
        BigDecimal amount = new BigDecimal("3000.00");

        // act
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(amount);

        // assert
        assertThat(isWithinLimit).isFalse();
    }

    @Test
    @DisplayName("Payment should be successful when amount is null")
    void shouldNotAcceptNullValue() {
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(null);
        assertThat(isWithinLimit).isFalse();
    }

    @Test
    @DisplayName("Payment should be successful when amount is zero")
    void shouldNotAcceptZeroValue() {
        assertThatThrownBy(() -> PaymentLimitValidator.isWithinLimit(BigDecimal.ZERO))
                .isInstanceOf(PaymentLimitException.class)
                .hasMessage("Amount must be greater than zero");
    }

    @Test
    @DisplayName("Payment should not be successful when amount is negative")
    void shouldNotAcceptNegativeValue() {
        assertThatThrownBy(() -> PaymentLimitValidator.isWithinLimit(new BigDecimal("-5.00")))
                .isInstanceOf(PaymentLimitException.class)
                .hasMessage("Amount must be greater than zero");
    }

    // ****** Técnica de Teste: Análise de Valor limite   ********

    // Sabendo que o limite diário é de R$ 2000.00

    // 1999.99          =             2000.00        =     2000.01
    //Inválido  Valor Base -1   Valor Base  Valor Base +1   Válido

    @Test
    @DisplayName("Payment should be successful when amount is below the daily limit")
    void shouldAcceptAmountBelowTheLimitInvalid() {
        BigDecimal amount = new BigDecimal("1999.99");
        assertThat(PaymentLimitValidator.isWithinLimit(amount)).isTrue();
    }

    @Test
    @DisplayName("Payment should be successful when amount equal the daily limit")
    void shouldAcceptAmountEqualToTheLimit() {
        BigDecimal amount = new BigDecimal("2000.00");
        assertThat(PaymentLimitValidator.isWithinLimit(amount)).isTrue();
    }

    @Test
    @DisplayName("Payment should not be successful when amount is higher than the daily limit")
    void shouldNotAcceptAmountHigherThanTheLimit() {
        BigDecimal amount = new BigDecimal("2000.01");
        assertThat(PaymentLimitValidator.isWithinLimit(amount)).isFalse();
    }

}
