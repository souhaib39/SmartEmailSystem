package com.souhaib.SmartEmailSystem.model;

import java.time.LocalDateTime;

import com.souhaib.SmartEmailSystem.Enum.EntityType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;


@Entity
@Table(name = "entities")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entitie {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 50)
    private EntityType entityType;
    
    @Column(name = "entity_value", nullable = false, columnDefinition = "TEXT")
    private String entityValue;
    
    @Column(name = "normalized_value", length = 255)
    private String normalizedValue;  
    @Column(name = "start_position")
    private Integer startPosition;

    @Column(name = "end_position")
    private Integer endPosition;

    @Column(name = "source_text", length = 50)
    private String sourceText;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "email_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Email email;
}