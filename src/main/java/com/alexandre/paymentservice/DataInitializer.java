package com.alexandre.paymentservice;

import com.alexandre.paymentservice.model.Payment;
import com.alexandre.paymentservice.model.enums.PaymentSource;
import com.alexandre.paymentservice.repository.PaymentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

// Importação estática: permite usar "PENDING" diretamente sem precisar escrever "PaymentStatus.PENDING".
import static com.alexandre.paymentservice.model.enums.PaymentStatus.PENDING;

/**
 * Classe responsável por popular (semear / "seed") o banco de dados com dados iniciais
 * logo após a inicialização da aplicação.
 *
 * Como o projeto utiliza o banco de dados H2 em memória (os dados são perdidos toda vez que
 * a aplicação é desligada), esta classe garante que já exista pelo menos um pagamento cadastrado
 * assim que o sistema sobe — muito útil para testes manuais, Swagger e desenvolvimento.
 *
 * Anotações e interfaces:
 * - {@code @Component}: Informa ao Spring que esta classe é um bean gerenciado, portanto será
 *   descoberta e instanciada automaticamente durante o Component Scan.
 * - {@code implements CommandLineRunner}: Interface funcional do Spring Boot cujo método {@code run}
 *   é executado automaticamente UMA ÚNICA VEZ logo após o contexto Spring estar completamente pronto.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    /**
     * Dependência do repositório de pagamentos usada para salvar o registro inicial no banco.
     * É marcada como {@code final} para garantir imutabilidade (a referência não muda após a construção).
     */
    private final PaymentRepository paymentRepository;

    /**
     * Construtor utilizado pelo Spring para realizar a Injeção de Dependência via Construtor.
     * Nota: Quando uma classe Spring possui apenas um construtor, a anotação {@code @Autowired}
     * é opcional — o Spring injeta automaticamente a implementação de {@link PaymentRepository}.
     *
     * @param paymentRepository Repositório JPA de pagamentos injetado pelo Spring.
     */
    public DataInitializer(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /**
     * Método da interface {@link CommandLineRunner} executado automaticamente na subida da aplicação.
     *
     * Passo a passo:
     * 1. Constrói um objeto {@link Payment} utilizando o padrão Builder (gerado pelo Lombok {@code @Builder}).
     * 2. Gera um UUID aleatório para representar o pagador ({@code payerId}).
     * 3. Define a origem do pagamento como {@code PIX}, valor como {@code 100.50} e status como {@code PENDING}.
     * 4. Persiste (salva) o pagamento no banco H2 através do {@code paymentRepository.save(...)}.
     *    Durante o save, o JPA dispara automaticamente o {@code @PrePersist} da entidade {@link Payment}
     *    para preencher o campo {@code createdAt} e gera o {@code id} automaticamente.
     *
     * @param args Argumentos de linha de comando recebidos pela aplicação (varargs {@code String...}).
     */
    @Override
    public void run(String ...args) {
        // Salva um pagamento de exemplo no banco de dados assim que a aplicação inicia.
        paymentRepository.save(
                // Inicia a construção fluente do objeto Payment usando o padrão Builder.
                Payment.builder()
                        // Gera um identificador único universal (UUID v4) aleatório para o pagador.
                        .payerId(UUID.randomUUID())
                        // Define o meio de pagamento como PIX (constante do enum PaymentSource).
                        .paymentSource(PaymentSource.PIX)
                        // Define o valor monetário de 100.50 usando BigDecimal (evita erros de precisão de ponto flutuante).
                        .amount(BigDecimal.valueOf(100.50))
                        // Define o status inicial como PENDING (pendente).
                        .status(PENDING)
                        // Finaliza o builder e retorna a instância de Payment pronta para ser salva.
                        .build());
    }
}
