package com.alexandre.paymentservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Classe de teste de integração básica ("Smoke Test" / teste de fumaça) da aplicação Spring Boot.
 *
 * Anotação:
 * - {@code @SpringBootTest}: Sobe o contexto completo da aplicação Spring Boot durante a execução
 *   do teste (carrega {@code application.yaml}, inicializa o banco H2, instancia todos os beans:
 *   Controllers, Services, Repositories, Configs e o {@code DataInitializer}).
 *   Se houver qualquer erro de configuração, bean faltando ou falha de injeção de dependência,
 *   o teste falhará automaticamente ao tentar subir o contexto.
 */
@SpringBootTest
class PaymentSystemApplicationTests {

	/**
	 * Teste padrão gerado pelo Spring Initializr que verifica se o contexto da aplicação
	 * carrega sem lançar exceções.
	 *
	 * Embora o corpo do método esteja vazio, ele é muito útil: basta o JUnit 5 ({@code @Test})
	 * executá-lo com {@code @SpringBootTest} na classe para validar toda a fiação (wiring) do Spring.
	 */
	@Test
	void contextLoads() {
		// Nenhum assert explícito é necessário: o teste passa se o Spring conseguir subir todo o contexto sem erros.
	}

}
