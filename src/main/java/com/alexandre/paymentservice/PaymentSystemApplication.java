// Define o pacote raiz da aplicação. O Spring Boot escaneia este pacote e todos os subpacotes
// automaticamente em busca de componentes (@Component, @Service, @Repository, @RestController, etc.).
package com.alexandre.paymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Classe principal (ponto de entrada / entry point) da aplicação Spring Boot "Payment System".
 *
 * Anotações utilizadas:
 * - {@code @EnableAsync}: Habilita o suporte à execução assíncrona de métodos no Spring.
 *   Com ela ativa, qualquer método anotado com {@code @Async} em beans gerenciados pelo Spring
 *   poderá ser executado em uma thread separada (em segundo plano), sem bloquear a thread principal.
 *
 * - {@code @SpringBootApplication}: É uma meta-anotação que reúne três anotações fundamentais:
 *   1. {@code @Configuration}: Permite registrar beans Spring nesta classe.
 *   2. {@code @EnableAutoConfiguration}: Configura automaticamente o projeto com base nas
 *      dependências presentes no pom.xml (ex: servidor Tomcat embutido, Hibernate/JPA, H2, Jackson, etc.).
 *   3. {@code @ComponentScan}: Procura e registra automaticamente todas as classes anotadas com
 *      estereótipos do Spring dentro do pacote {@code com.alexandre.paymentservice} e seus subpacotes.
 */
@EnableAsync
@SpringBootApplication
public class PaymentSystemApplication {

	/**
	 * Método principal (main) que inicia a execução da JVM e sobe todo o contexto do Spring Boot.
	 *
	 * Passo a passo do que acontece ao executar este método:
	 * 1. Cria o ApplicationContext (container de injeção de dependências do Spring).
	 * 2. Carrega as propriedades do arquivo {@code application.yaml}.
	 * 3. Inicializa o banco de dados em memória H2 e cria/atualiza as tabelas via Hibernate/JPA.
	 * 4. Instancia e conecta (injeta) todos os beans (Controllers, Services, Repositories, etc.).
	 * 5. Executa classes que implementam {@code CommandLineRunner} (como o {@link DataInitializer}).
	 * 6. Sobe o servidor web embutido (Tomcat, por padrão na porta 8080) pronto para receber requisições HTTP.
	 *
	 * @param args Argumentos de linha de comando opcionais passados ao iniciar a aplicação
	 *             (ex: {@code --server.port=8081}).
	 */
	public static void main(String[] args) {
		// Dispara a inicialização da aplicação Spring Boot usando esta classe como configuração primária.
		SpringApplication.run(PaymentSystemApplication.class, args);
	}

}
