package com.lidfe.body3d.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade para alterações visuais em modelos 3D (shaders)
 * Permite aplicar alterações clínicas dinamicamente sem criar novas texturas
 */
@Entity
@Table(name = "model_3d_alterations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Model3DAlteration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private Model3D model;

    /**
     * Coordenadas da alteração (x, y, z) - posição no modelo 3D
     */
    @Column(name = "position_x")
    private Double positionX;

    @Column(name = "position_y")
    private Double positionY;

    @Column(name = "position_z")
    private Double positionZ;

    /**
     * Tipo de alteração visual
     */
    @Column(name = "alteration_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private AlterationType type;

    /**
     * Parâmetros do shader em JSON
     * Ex: {"color": "#FF0000", "intensity": 0.8, "pulsation": true}
     */
    @Column(name = "shader_params", columnDefinition = "TEXT")
    private String shaderParams;

    /**
     * Severidade da alteração (0-100)
     */
    @Column(nullable = false)
    private Integer severity;

    /**
     * Descrição da alteração
     */
    @Column(length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Tipos de alteração visual suportados
     */
    public enum AlterationType {
        INFLAMMATION("Inflamação"),
        FRACTURE("Fratura"),
        TUMOR("Tumor"),
        SWELLING("Inchaço"),
        DISCOLORATION("Descoloração"),
        SCAR("Cicatriz"),
        OTHER("Outra");

        private final String description;

        AlterationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
