package com.souhaib.SmartEmailSystem.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "emails")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Email {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String gmailId;

    @Column(name = "thread_id", length = 255)
    private String threadId;
    
    @Column(name = "subject", columnDefinition = "TEXT")
    private String subject;
    
    @Column(name = "from_email", length = 255)
    private String fromEmail;
    
    @Column(name = "to_email", length = 255)
    private String toEmail;
    
    @Column(name = "snippet", columnDefinition = "TEXT")
    private String snippet;
    
    @Column(name = "received_at")
    private LocalDateTime receivedAt;

   @Column(name = "labels", columnDefinition = "TEXT" )
    private String labels;
    
    @Column(name = "processed")
    @Builder.Default
    private Boolean processed = false;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore  
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private UserGmail user;

    @OneToOne(mappedBy = "email", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore  
    @ToString.Exclude  
    @EqualsAndHashCode.Exclude
    private Classification classification;

    @OneToMany(mappedBy = "email", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY )
    @Builder.Default
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Entitie> entities = new ArrayList<>();
}
