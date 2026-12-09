package com.alexandre.paymentservice.service;

import com.alexandre.paymentservice.dto.PaymentRequest;
import com.alexandre.paymentservice.dto.PaymentResponse;
import com.alexandre.paymentservice.dto.PaymentUpdateRequest;
import com.alexandre.paymentservice.exceptions.PaymentLimitException;
import com.alexandre.paymentservice.exceptions.PaymentNotFoundException;
import com.alexandre.paymentservice.model.Payment;
import com.alexandre.paymentservice.model.enums.PaymentStatus;
import com.alexandre.paymentservice.repository.PaymentRepository;
import com.alexandre.paymentservice.validator.PaymentLimitValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Camada de Serviço (Service) responsável por concentrar todas as regras de negócio de pagamentos.
 *
 * Papel na arquitetura em camadas:
 * - Fica entre o {@code PaymentController} (camada HTTP) e o {@code PaymentRepository} (camada de banco).
 * - Valida regras de negócio (como o limite diário de 2000.00 por pagador).
 * - Gerencia transações de banco de dados ({@code @Transactional}).
 * - Converte entidades JPA ({@link Payment}) para DTOs de resposta ({@link PaymentResponse}) usando {@link ModelMapper}.
 * - Lança exceções de domínio ({@link PaymentNotFoundException}, {@link PaymentLimitException}) quando regras falham.
 *
 * Anotações da classe:
 * - {@code @Service}: Estereótipo do Spring que marca esta classe como um bean de regra de negócio,
 *   registrando-a no container para ser injetada no {@code PaymentController}.
 * - {@code @Slf4j} (Lombok): Gera automaticamente um campo estático {@code private static final Logger log = ...}
 *   da biblioteca SLF4J/Logback para registrar logs estruturados (ex: {@code log.info(...)}).
 * - {@code @RequiredArgsConstructor} (Lombok): Gera automaticamente o construtor para injetar o atributo
 *   {@code final paymentRepository}.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    /**
     * Repositório JPA usado para consultar e persistir entidades {@link Payment} no banco de dados.
     */
    private final PaymentRepository paymentRepository;

    /**
     * Cria um novo pagamento após validar o limite diário do pagador.
     *
     * Anotação:
     * - {@code @Transactional}: Executa todo este método dentro de uma transação de banco de dados.
     *   Se tudo correr bem, o Spring faz {@code commit} ao final. Se qualquer {@code RuntimeException}
     *   (como {@link PaymentLimitException}) for lançada, o Spring faz {@code rollback} automático,
     *   garantindo integridade dos dados.
     *
     * Passo a passo:
     * 1. Chama {@link #checkDailyLimit(PaymentRequest)} para verificar se o novo pagamento não faz o
     *    pagador ultrapassar o limite diário de 2000.00.
     * 2. Monta a entidade {@link Payment} copiando os dados do DTO {@code paymentRequest} e definindo
     *    o status inicial obrigatoriamente como {@link PaymentStatus#PENDING}.
     * 3. Salva a entidade no banco via {@code paymentRepository.save(payment)} (o JPA gera o {@code id}
     *    e dispara o {@code @PrePersist} para preencher {@code createdAt}).
     * 4. Registra um log informativo com o ID gerado.
     * 5. Converte a entidade salva ({@link Payment}) em um DTO ({@link PaymentResponse}) usando
     *    {@link ModelMapper} e retorna ao Controller.
     *
     * @param paymentRequest Dados do pagamento enviados pelo cliente.
     * @return {@link PaymentResponse} representando o pagamento salvo no banco.
     */
    @Transactional
    public PaymentResponse createPayment(PaymentRequest paymentRequest) {
        // Passo 1: Valida se a soma dos pagamentos do pagador hoje + valor atual está dentro do limite.
        checkDailyLimit(paymentRequest);

        // Passo 2: Constrói a nova entidade Payment (usando inferência de tipo 'var' do Java).
        // Note que o status inicial é sempre definido pelo sistema como PENDING (nunca confia no cliente).
        var payment = Payment.builder()
                .payerId(paymentRequest.getPayerId())
                .paymentSource(paymentRequest.getPaymentSource())
                .amount(paymentRequest.getAmount())
                .status(PaymentStatus.PENDING)
                .build();

        // Passo 3: Persiste o objeto no banco H2. O retorno 'savedPayment' já vem com o 'id' e 'createdAt' preenchidos.
        var savedPayment = paymentRepository.save(payment);

        // Passo 4: Grava no log o sucesso da criação (o "{}" é um placeholder eficiente do SLF4J).
        log.info("Payment created with ID: {}", savedPayment.getId());

        // Passo 5: Mapeia automaticamente os atributos da entidade Payment para o DTO PaymentResponse e retorna.
        return new ModelMapper().map(savedPayment, PaymentResponse.class);
    }

    /**
     * Atualiza o status de um pagamento já existente no banco de dados.
     *
     * Anotação:
     * - {@code @Transactional}: Garante atomicidade na busca e atualização do registro.
     *
     * Passo a passo:
     * 1. Busca o pagamento pelo {@code paymentId}. O método {@code findById} retorna um {@code Optional<Payment>}.
     * 2. Caso o {@code Optional} esteja vazio (ID inexistente), {@code orElseThrow} lança
     *    {@link PaymentNotFoundException}, resultando em HTTP 404.
     * 3. Extrai o novo status desejado de {@code updateRequest}.
     * 4. Altera o status no objeto {@code payment} e salva a alteração no banco.
     * 5. Registra a atualização nos logs.
     * 6. Converte a entidade atualizada para {@link PaymentResponse} e retorna.
     *
     * @param paymentId     ID do pagamento a ser atualizado.
     * @param updateRequest DTO contendo o novo status ({@code PENDING}, {@code PAID} ou {@code FRAUD}).
     * @return {@link PaymentResponse} refletindo o pagamento atualizado.
     */
    @Transactional
    public PaymentResponse updatePayment(Long paymentId, PaymentUpdateRequest updateRequest) {
        // Passo 1 e 2: Busca no banco ou lança exceção de "não encontrado" se o Optional estiver vazio.
        var payment = paymentRepository.findById(paymentId).orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        // Passo 3: Lê o novo status enviado na requisição.
        var newStatus = updateRequest.getStatus();

        // Passo 4: Atualiza o campo status na entidade e persiste o UPDATE no banco de dados.
        payment.setStatus(newStatus);
        var updatedPayment = paymentRepository.save(payment);

        // Passo 5: Loga o ID do pagamento atualizado e o novo status aplicado.
        log.info("Payment updated with ID: {}, new status: {}", paymentId, newStatus);

        // Passo 6: Converte a entidade atualizada para PaymentResponse e retorna.
        return new ModelMapper().map(updatedPayment, PaymentResponse.class);
    }

    /**
     * Busca um único pagamento pelo seu identificador (ID).
     *
     * Passo a passo:
     * 1. Consulta o banco usando {@code paymentRepository.findById(paymentId)}.
     * 2. Se não existir, lança {@link PaymentNotFoundException} (tratada como HTTP 404).
     * 3. Se existir, converte a entidade para {@link PaymentResponse} via {@link ModelMapper}.
     *
     * @param paymentId ID do pagamento procurado.
     * @return {@link PaymentResponse} com os dados do pagamento encontrado.
     */
    public PaymentResponse getPaymentById(Long paymentId) {
        // Busca o pagamento pelo ID; se não encontrar, lança PaymentNotFoundException.
        var payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));
        // Converte a entidade encontrada para o DTO de resposta.
        return new ModelMapper().map(payment, PaymentResponse.class);
    }

    /**
     * Retorna todos os pagamentos cadastrados no banco de dados.
     *
     * Passo a passo (usando Java Stream API):
     * 1. {@code paymentRepository.findAll()}: Busca a lista de todas as entidades {@code List<Payment>}.
     * 2. {@code .stream()}: Abre um fluxo funcional de elementos sobre a lista.
     * 3. {@code .map(...)}: Transforma cada objeto {@link Payment} em um {@link PaymentResponse} via {@link ModelMapper}.
     * 4. {@code .collect(Collectors.toList())}: Coleta os elementos transformados em uma nova {@code List<PaymentResponse>}.
     *
     * @return Lista de todos os pagamentos em formato {@link PaymentResponse}.
     */
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(payment -> new ModelMapper().map(payment, PaymentResponse.class))
                .collect(Collectors.toList());
    }

    /**
     * Retorna todos os pagamentos pertencentes a um pagador específico ({@code payerId}).
     *
     * Passo a passo:
     * 1. Chama a consulta derivada {@code findAllByPayerId(payerId)} no repositório.
     * 2. Usa {@code Stream.map()} para converter cada entidade {@link Payment} em {@link PaymentResponse}.
     * 3. Coleta e devolve a lista resultante.
     *
     * @param payerId UUID do pagador.
     * @return Lista de {@link PaymentResponse} daquele pagador (vazia se o pagador não tiver pagamentos).
     */
    public List<PaymentResponse> getPaymentsByPayerId(UUID payerId) {
        return paymentRepository.findAllByPayerId(payerId).stream()
                .map(payment -> new ModelMapper().map(payment, PaymentResponse.class))
                .collect(Collectors.toList());
    }

    /**
     * Método auxiliar privado que implementa a regra de negócio de LIMITE DIÁRIO de pagamentos por pagador.
     *
     * Regra de negócio:
     * Um mesmo pagador ({@code payerId}) não pode ultrapassar o teto diário definido em
     * {@link PaymentLimitValidator} (2000.00) somando todos os seus pagamentos realizados no dia atual.
     *
     * Passo a passo:
     * 1. Obtém a data de hoje ({@code LocalDate.now()}).
     * 2. Calcula o início exato do dia ({@code 00:00:00} de hoje) e o fim do intervalo ({@code 00:00:00} de amanhã).
     * 3. Consulta no banco a soma ({@code dailyTotal}) de todos os pagamentos já feitos por este pagador hoje.
     * 4. Faz uma checagem defensiva: se {@code dailyTotal} vier nulo (ex: em mocks de testes unitários),
     *    assume {@code BigDecimal.ZERO} para evitar {@code NullPointerException}.
     * 5. Soma {@code dailyTotal + paymentRequest.getAmount()} obtendo o {@code novoTotal} projetado.
     * 6. Valida {@code novoTotal} usando {@link PaymentLimitValidator#isWithinLimit(BigDecimal)}.
     * 7. Se ultrapassar o limite (retornar {@code false}), lança {@link PaymentLimitException},
     *    interrompendo a criação do pagamento (e devolvendo HTTP 400 pelo GlobalExceptionHandler).
     *
     * @param paymentRequest Requisição contendo o {@code payerId}, {@code amount} e {@code paymentSource}.
     */
    private void checkDailyLimit(PaymentRequest paymentRequest) {
        // Passo 1: Obtém apenas a data de hoje (ano-mês-dia, sem horário).
        LocalDate today = LocalDate.now();
        // Passo 2: Define a janela de 24 horas do dia atual: [hoje 00:00:00, amanhã 00:00:00).
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        // Passo 3: Consulta no repositório quanto este pagador já gastou no dia de hoje.
        BigDecimal dailyTotal = paymentRepository
                .sumPaymentsByPayerIdAndDate(paymentRequest.getPayerId(), startOfDay, endOfDay);

        // Passo 4: Proteção contra retorno nulo (especialmente útil em testes unitários com Mockito
        // caso o mock do repositório não tenha sido configurado para retornar 0).
        if (dailyTotal == null) {
            dailyTotal = BigDecimal.ZERO;
        }

        // Passo 5: Calcula qual será o total acumulado do dia se este novo pagamento for aprovado.
        // Nota: BigDecimal é imutável, portanto .add() retorna um NOVO objeto BigDecimal.
        BigDecimal novoTotal = dailyTotal.add(paymentRequest.getAmount());

        // Passo 6 e 7: Verifica no validador se o novo total acumulado respeita o teto de 2000.00.
        if (!PaymentLimitValidator.isWithinLimit(novoTotal)) {
            // Caso exceda, lança a exceção de domínio que abortará a transação e retornará HTTP 400.
            throw new PaymentLimitException("Daily payment limit exceeded for source: "
                + paymentRequest.getPaymentSource());
        }
    }
}
