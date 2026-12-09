package com.alexandre.paymentservice.config;

import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Classe de configuração do SpringDoc / OpenAPI (Swagger UI).
 *
 * O SpringDoc é a biblioteca responsável por integrar a especificação OpenAPI (antigo Swagger)
 * com o Spring Boot, permitindo visualizar e testar os endpoints da API pelo navegador
 * (acessível via {@code /swagger-ui.html}, conforme configurado no {@code application.yaml}).
 *
 * Por que esta classe existe?
 * Em algumas combinações de versões do Spring Boot com o SpringDoc (especialmente quando
 * {@code springdoc.api-docs.enabled: false} está definido no {@code application.yaml} para usar
 * um arquivo estático {@code openapi.yaml}), declarar explicitamente esses beans garante que
 * o SpringDoc consiga inicializar corretamente o Swagger UI e o serializador JSON (ObjectMapper).
 *
 * Anotação:
 * - {@code @Configuration}: Indica ao Spring que esta classe contém definições de beans
 *   (métodos anotados com {@code @Bean}) que devem ser registrados e gerenciados pelo container Spring.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Registra o bean principal de configuração interna do SpringDoc.
     *
     * @return Nova instância de {@link SpringDocConfiguration} gerenciada pelo Spring.
     */
    @Bean
    SpringDocConfiguration springDocConfiguration() {
        return new SpringDocConfiguration();
    }

    /**
     * Registra o bean que armazena as propriedades de configuração do SpringDoc
     * (carregadas a partir do prefixo {@code springdoc.*} no {@code application.yaml}).
     *
     * @return Nova instância de {@link SpringDocConfigProperties}.
     */
    @Bean
    SpringDocConfigProperties springDocConfigProperties() {
        return new SpringDocConfigProperties();
    }

    /**
     * Registra o provedor de {@code ObjectMapper} (biblioteca Jackson) utilizado pelo SpringDoc
     * para serializar/desserializar JSON e YAML na documentação OpenAPI.
     *
     * Note como o Spring injeta automaticamente o bean {@link SpringDocConfigProperties}
     * criado no método acima como parâmetro deste método.
     *
     * @param springDocConfigProperties Propriedades do SpringDoc injetadas pelo container Spring.
     * @return Nova instância de {@link ObjectMapperProvider} configurada com as propriedades.
     */
    @Bean
    ObjectMapperProvider objectMapperProvider(SpringDocConfigProperties springDocConfigProperties) {
        return new ObjectMapperProvider(springDocConfigProperties);
    }
}
