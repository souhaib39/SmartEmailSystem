package com.souhaib.SmartEmailSystem.service.processing;

import com.souhaib.SmartEmailSystem.Enum.Category;
import com.souhaib.SmartEmailSystem.Enum.Priority;
import com.souhaib.SmartEmailSystem.Enum.ProcessingType;
import com.souhaib.SmartEmailSystem.dto.request.ClassificationRequest;
import com.souhaib.SmartEmailSystem.model.Classification;
import com.souhaib.SmartEmailSystem.model.Email;
import com.souhaib.SmartEmailSystem.repository.ClassificationRepository;
import com.souhaib.SmartEmailSystem.repository.EmailRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClassificationService {


    private final ClassificationRepository classificationRepository;
    private final EmailRepository emailRepository;
    private static final BigDecimal MIN_CONFIDENCE_FOR_AI = new BigDecimal("0.70");


   @Transactional
    public Classification classifyEmail(ClassificationRequest classificationRequest) {
        
        Email email = emailRepository.findByGmailId(classificationRequest.getGmailId())
            .orElseThrow(() -> new RuntimeException("Email not found: " + classificationRequest.getGmailId()));
        
        Optional<Classification> existing = classificationRepository.findByEmail(email);
        
        if (existing.isPresent()) {
            log.info("Classification already exists for: {}, updating...", classificationRequest.getGmailId());
            
            Classification classification = existing.get();
            classification.setCategory(classificationRequest.getCategory());
            classification.setPriority(classificationRequest.getPriority());
            classification.setConfidenceScore(classificationRequest.getConfidenceScore());
            classification.setProcessingType(determineProcessingType(classificationRequest));
            classification.setProcessedAt(LocalDateTime.now());
            
            return classificationRepository.save(classification);
      }
        
        log.info("Creating new classification for: {}", classificationRequest.getGmailId());
        return classificationRepository.save(mapToClassification(classificationRequest, email));
    }     


    private Classification mapToClassification(ClassificationRequest ai, Email email) {
        return Classification.builder()
                .category(ai.getCategory())
                .priority(ai.getPriority())
                .summary(null)
                .confidenceScore(ai.getConfidenceScore())
                .processingType(determineProcessingType(ai))
                .email(email)
                .build();
    }

    private ProcessingType determineProcessingType(ClassificationRequest response){

        if (response.getConfidenceScore().compareTo(MIN_CONFIDENCE_FOR_AI) < 0) {
            return ProcessingType.NONE;
        }

        boolean isDeepCategory = response.getCategory() == Category.FINANCE || response.getCategory() == Category.TRAVEL ||
                response.getCategory() == Category.SUPPORT || response.getCategory() == Category.SHOPPING ||
                response.getCategory() == Category.EDUCATION || response.getCategory() == Category.HEALTH;

        if (isDeepCategory && response.getPriority() != Priority.LOW) {
            return ProcessingType.DEEP;   // Entities + Summary
        }

        boolean isLightCategory = response.getCategory() == Category.WORK || response.getCategory() == Category.NEWS ||
                response.getCategory() == Category.PERSONAL || response.getCategory() == Category.SOCIAL ||
                response.getCategory() == Category.PROMOTIONS;

        if (isLightCategory && response.getPriority() != Priority.LOW) {
            return ProcessingType.LIGHT;  // Summary only
        }


        return ProcessingType.NONE;
    }
}



