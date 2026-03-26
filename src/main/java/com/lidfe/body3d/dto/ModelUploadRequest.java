package com.lidfe.body3d.dto;

import com.lidfe.body3d.model.Model3D;
import lombok.Data;

/**
 * DTO para requisição de upload de modelo 3D
 */
@Data
public class ModelUploadRequest {
    private String name;
    private String description;
    private Model3D.ModelType type;
    private Model3D.MedicalCondition medicalCondition;
    private Integer severity;
    private String userId;
}


