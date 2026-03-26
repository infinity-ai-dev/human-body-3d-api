package com.lidfe.body3d;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * LIDFE Human Body 3D API
 * 
 * API para processamento, renderização e gerenciamento de modelos 3D do corpo humano.
 * Utiliza jMonkeyEngine para processamento 3D e Spring Boot para REST API.
 * 
 * Funcionalidades:
 * - Upload e processamento de modelos 3D
 * - Conversão entre formatos (OBJ, FBX, glTF)
 * - Geração de thumbnails
 * - Visualização de condições médicas (gordura no fígado, veias inflamadas, etc.)
 * - Integração com Supabase Storage
 * 
 * @author LIDFE Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
public class HumanBody3dApiApplication {

    public static void main(String[] args) {
        var context = SpringApplication.run(HumanBody3dApiApplication.class, args);
        var env = context.getEnvironment();
        var activeProfile = env.getActiveProfiles().length > 0 ? env.getActiveProfiles()[0] : "default";
        
        String apiUrl;
        String docsUrl;
        
        // Se base-url estiver configurada, usar ela (produção)
        String configuredBaseUrl = env.getProperty("app.base-url");
        if (configuredBaseUrl != null && !configuredBaseUrl.isEmpty()) {
            apiUrl = configuredBaseUrl + env.getProperty("server.servlet.context-path", "/api/v1");
            docsUrl = apiUrl + "/swagger-ui.html";
        } else if ("prod".equals(activeProfile)) {
            // Em produção, usar a URL de produção
            apiUrl = "https://api.corpohumano3d.mayacrm.shop/api/v1";
            docsUrl = "https://api.corpohumano3d.mayacrm.shop/api/v1/swagger-ui.html";
        } else {
            // Em desenvolvimento, usar localhost
            String port = env.getProperty("server.port", "8080");
            String ctx = env.getProperty("server.servlet.context-path", "/api/v1");
            apiUrl = "http://localhost:" + port + ctx;
            docsUrl = apiUrl + "/swagger-ui.html";
        }
        
        // Mensagem simples e clara que funciona com qualquer tamanho de URL
        System.out.println("\n" +
            "═══════════════════════════════════════════════════════════\n" +
            "   LIDFE Human Body 3D API - Inicializada com Sucesso!\n" +
            "═══════════════════════════════════════════════════════════\n" +
            "   🌐 API: " + apiUrl + "\n" +
            "   📚 Docs: " + docsUrl + "\n" +
            "   🎨 Powered by jMonkeyEngine 3.6.1\n" +
            "═══════════════════════════════════════════════════════════\n"
        );
    }
}

