package com.souhaib.SmartEmailSystem.service.processing;


import com.souhaib.SmartEmailSystem.dto.request.SummaryRequest;
import com.souhaib.SmartEmailSystem.model.Classification;
import com.souhaib.SmartEmailSystem.model.Email;
import com.souhaib.SmartEmailSystem.repository.ClassificationRepository;
import com.souhaib.SmartEmailSystem.repository.EmailRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SummaryService {

    private final ClassificationRepository classificationRepository;
    private final EmailRepository emailRepository;

    @Transactional
    public Classification SummaryEmail(SummaryRequest summaryResponse) {

        Email email = emailRepository.findByGmailId(summaryResponse.getGmailId())
                .orElseThrow(() -> new RuntimeException("Email not found: " + summaryResponse.getGmailId()));

        Optional<Classification> existing = classificationRepository.findByEmail(email);

        if (existing.isPresent()) {
            log.info("Classification already exists for: {}, updating...", summaryResponse.getGmailId());
            if (existing.isPresent()) {
                log.info("Classification exists for: {}, updating summary...", summaryResponse.getGmailId());
                Classification classification = existing.get();
                classification.setSummary(summaryResponse.getSummary());
                classification.setProcessedAt(LocalDateTime.now());
                return classificationRepository.save(classification);
            }
        }

        log.info("Creating new classification for: {}", summaryResponse.getGmailId());
        return classificationRepository.save(mapToSummary(summaryResponse,email));
    }

    private Classification mapToSummary(SummaryRequest summaryRequest, Email email){
        return Classification.builder()
                .summary(summaryRequest.getSummary())
                .email(email)
                .build();
    }

}
