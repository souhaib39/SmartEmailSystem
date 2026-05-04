package com.souhaib.SmartEmailSystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.souhaib.SmartEmailSystem.Enum.Category;
import com.souhaib.SmartEmailSystem.Enum.Priority;
import com.souhaib.SmartEmailSystem.Enum.ProcessingType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import lombok.*;


@Entity
@Table(name = "classifications")
@Data   
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Classification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_required")
    @Builder.Default
    private  ProcessingType processingType = ProcessingType.NONE;

    @Column(name = "confidence_score")
    private BigDecimal confidenceScore;  // 0.0 - 1.0
    
    @CreationTimestamp
    @Column(name = "processed_at")
    private LocalDateTime processedAt;


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "email_id", unique = true, nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Email email;
}