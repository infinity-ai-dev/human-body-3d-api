package com.lidfe.body3d.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

/**
 * Serviço para integração com Fileserver (files.mayacrm.shop)
 * Os arquivos são servidos diretamente do host via nginx com autenticação por token
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SupabaseStorageService {

    private final RestTemplate restTemplate;

    @Value("${app.fileserver.base-url:https://files.mayacrm.shop}")
    private String fileserverBaseUrl;

    @Value("${app.fileserver.auth-token:NxGqBUbZiaVIuQhGe5KHflXlRVH20piplO39wNwhOuiPh2F11H}")
    private String fileserverAuthToken;

    /**
     * Retorna a URL do arquivo no fileserver
     * 
     * NOTA: Os arquivos devem ser colocados manualmente no diretório /root/human-body-3d/ do servidor.
     * Este método apenas retorna a URL onde o arquivo será servido.
     * 
     * @param localFilePath Caminho local do arquivo (não usado, mantido para compatibilidade)
     * @param originalFileName Nome do arquivo no fileserver
     * @return URL completa do arquivo no fileserver com token
     */
    public String uploadFile(String localFilePath, String originalFileName) {
        // Os arquivos já devem estar no fileserver em /root/human-body-3d/
        // Apenas retornamos a URL onde o arquivo será servido
        String publicUrl = getPublicUrl(originalFileName);
        log.info("URL do arquivo no fileserver: {}", publicUrl);
        return publicUrl;
    }

    /**
     * Deleta um arquivo do fileserver
     * 
     * NOTA: A deleção deve ser feita manualmente no servidor removendo o arquivo de /root/human-body-3d/
     * Este método apenas registra a operação.
     */
    public void deleteFile(String fileUrl) {
        try {
            // Extrair nome do arquivo da URL
            String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
            // Remover query parameters se houver (ex: ?token=...)
            if (fileName.contains("?")) {
                fileName = fileName.substring(0, fileName.indexOf("?"));
            }
            
            log.warn("Deleção de arquivo no fileserver deve ser feita manualmente: {}", fileName);
            log.info("Para deletar, remova o arquivo de /root/human-body-3d/{} no servidor", fileName);

        } catch (Exception e) {
            log.error("Erro ao processar deleção de arquivo", e);
            throw new RuntimeException("Erro ao processar deleção: " + e.getMessage(), e);
        }
    }

    /**
     * Obtém URL pública de um arquivo no fileserver
     * 
     * A URL retornada NÃO inclui o token. O token deve ser enviado no header
     * Authorization: Bearer <token> quando fizer a requisição HTTP.
     * 
     * @param fileName Nome do arquivo (ex: "corpo-humano.glb")
     * @return URL completa sem token (token deve ser enviado no header Authorization)
     */
    public String getPublicUrl(String fileName) {
        // Remover barras iniciais se houver
        String cleanFileName = fileName.startsWith("/") 
            ? fileName.substring(1) 
            : fileName;
        
        // Remover query parameters se houver (caso venha com ?token=...)
        if (cleanFileName.contains("?")) {
            cleanFileName = cleanFileName.substring(0, cleanFileName.indexOf("?"));
        }
        
        // Construir path completo: /human-body-3d/<nome_do_arquivo>
        String filePath = "human-body-3d/" + cleanFileName;
        
        // Retornar URL sem token (token será enviado no header Authorization: Bearer)
        return String.format(
            "%s/%s",
            fileserverBaseUrl,
            filePath
        );
    }

    /**
     * Obtém o token de autenticação do fileserver
     * 
     * @return Token para ser usado no header Authorization: Bearer <token>
     */
    public String getAuthToken() {
        return fileserverAuthToken;
    }

    /**
     * Obtém headers HTTP para requisições ao fileserver
     * 
     * @return HttpHeaders configurado com Authorization Bearer token
     */
    public HttpHeaders getAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + fileserverAuthToken);
        headers.set("Accept", "*/*");
        return headers;
    }
}

