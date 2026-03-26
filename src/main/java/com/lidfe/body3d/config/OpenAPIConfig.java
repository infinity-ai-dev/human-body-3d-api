package com.lidfe.body3d.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuração do OpenAPI/Swagger
 */
@Configuration
public class OpenAPIConfig {

    @Value("${server.port}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:" + serverPort + "/api/v1");
        localServer.setDescription("Servidor local");

        Contact contact = new Contact();
        contact.setName("LIDFE Team");
        contact.setEmail("contato@lidfe.com");

        License license = new License()
            .name("Proprietário")
            .url("https://lidfe.com/license");

        Info info = new Info()
            .title("LIDFE Human Body 3D API")
            .version("1.0.0")
            .description("API REST para processamento e gerenciamento de modelos 3D do corpo humano. " +
                "Suporta upload de modelos, conversão de formatos, visualização de condições médicas e integração com o app Flutter LIDFE.")
            .contact(contact)
            .license(license);

        return new OpenAPI()
            .info(info)
            .servers(List.of(localServer));
    }
}


