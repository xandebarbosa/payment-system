package com.alexandre.paymentservice.unit;

import com.alexandre.paymentservice.dto.PaymentRequest;
import com.alexandre.paymentservice.model.enums.PaymentSource;
import com.alexandre.paymentservice.model.enums.PaymentStatus;
import com.alexandre.paymentservice.repository.PaymentRepository;
import com.alexandre.paymentservice.service.PaymentService;
import com.alexandre.paymentservice.validator.PaymentLimitValidator;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @InjectMocks
    private PaymentService paymentService;

    @Test
    @DisplayName("Should save the payment when daily limit is not reached")
    void shouldSavePaymentWhenAmountIsNotExceedDailyLimit() {
        when(paymentRepository.sumPaymentsByPayerIdAndDate(any(), any(), any()))
                .thenReturn(new BigDecimal("200.00"));

        when(paymentRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var paymentRequest = PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.PIX)
                .amount(new BigDecimal("100.50"))
                .build();

        var savedPayment = paymentService.createPayment(paymentRequest);

        assertThat(savedPayment.getPayerId()).isEqualTo(paymentRequest.getPayerId());
        assertThat(savedPayment.getPaymentSource()).isEqualTo(PaymentSource.PIX);
        assertThat(savedPayment.getAmount()).isEqualByComparingTo(paymentRequest.getAmount());
        assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.PENDING);

        verify(paymentRepository).save(any());
    }

    @Test
    @DisplayName("Should not save the payment when amount exceeds daily limit")
    void shouldThrownExceptionWhenAmountExceedDailyLimit() {
        when(paymentRepository.sumPaymentsByPayerIdAndDate(any(), any(), any()))
                .thenReturn(new BigDecimal("8000.00"));

        var paymentRequest = PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.CREDIT_CARD)
                .amount(new BigDecimal("2500.00"))
                .build();

        assertThatThrownBy(() -> paymentService.createPayment(paymentRequest))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Daily payment limit exceeded for source:");
    }

    @Test
    @DisplayName("Should not save the payment when amount is zero")
    void shouldThrownExceptionWhenAmountIsZero() {
        when(paymentRepository.sumPaymentsByPayerIdAndDate(any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        var paymentRequest = PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.CREDIT_CARD)
                .amount(BigDecimal.ZERO)
                .build();

        assertThatThrownBy(() -> paymentService.createPayment(paymentRequest))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Amount must be greater than zero");
    }

    @Test
    @DisplayName("Should not save the payment when amount is negative")
    void shouldThrownExceptionWhenAmountIsNegative() {
        when(paymentRepository.sumPaymentsByPayerIdAndDate(any(), any(), any()))
                .thenReturn(new BigDecimal("-100.00"));

        var paymentRequest = PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.CREDIT_CARD)
                .amount(new BigDecimal("-2500.00"))
                .build();

        assertThatThrownBy(() -> paymentService.createPayment(paymentRequest))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Amount must be greater than zero");
    }

    ///
}
