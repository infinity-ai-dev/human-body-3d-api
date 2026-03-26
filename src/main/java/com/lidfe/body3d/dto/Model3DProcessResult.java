package com.lidfe.body3d.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resultado do processamento de um modelo 3D
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Model3DProcessResult {
    private boolean success;
    private String message;
    private Integer vertexCount;
    private Integer polygonCount;
    private Long fileSize;
    private String processedFileUrl;
    private String thumbnailUrl;
    private String error;
}


