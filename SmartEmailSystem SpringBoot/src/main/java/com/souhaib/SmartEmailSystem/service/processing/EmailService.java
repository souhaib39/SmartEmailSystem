package com.souhaib.SmartEmailSystem.service.processing;

import com.souhaib.SmartEmailSystem.dto.request.EmailRequest;
import com.souhaib.SmartEmailSystem.dto.response.EmailSimpleResponse;
import com.souhaib.SmartEmailSystem.exception.Auth.UserNotFoundException;
import com.souhaib.SmartEmailSystem.model.Email;
import com.souhaib.SmartEmailSystem.model.UserGmail;
import com.souhaib.SmartEmailSystem.repository.EmailRepository;
import com.souhaib.SmartEmailSystem.repository.UserGmailRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional; 
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final UserGmailRepository userGmailRepository;
    private final EmailRepository emailRepository;

   
    @Transactional 
    public Email processIncomingEmails(EmailRequest emailRequest) {

        log.debug("Processing incoming email: {}", emailRequest.getGmailId());

        UserGmail user = userGmailRepository.findByFirebaseUid(emailRequest.getUid())
            .orElseThrow(() -> {
                log.warn("User not found: {}", emailRequest.getUid());
                return new UserNotFoundException(emailRequest.getUid());
            });

       return emailRepository.findByGmailIdAndUser_FirebaseUid(emailRequest.getGmailId(), emailRequest.getUid())
            .map(existing -> {
                log.info("Email already exists: {}", emailRequest.getGmailId());
                return existing;
            })
            .orElseGet(() -> {
                Email newEmail = DtoToEntity(emailRequest, user);
                Email saved = emailRepository.save(newEmail);
                log.info("New email saved: {} for user: {}", saved.getGmailId(), user.getGmailEmail());
                return saved;
            });
    }

    @Transactional
    public Email markAsProcessed(String gmailId) {
        // 1. Fetch the email safely from the Optional
        Email email = emailRepository.findByGmailId(gmailId)
            .orElseThrow(() -> new NoSuchElementException("Email with Gmail ID " + gmailId + " not found"));

        email.setProcessed(true);

        return emailRepository.save(email);
    }

    @Transactional(readOnly = true)
    public List<EmailSimpleResponse> getSimpleEmails(String firebaseUid) {

      List<Email> emails = emailRepository.findAllByFirebaseUidWithDetails(firebaseUid);

      return emails.stream().map(email -> {
    
        List<EmailSimpleResponse.EntityDTO> entityDTOs = Optional.ofNullable(email.getEntities())
            .orElse(java.util.Collections.emptyList())
            .stream()
            .map(entity -> {
                EmailSimpleResponse.EntityDTO dto = new EmailSimpleResponse.EntityDTO();
                dto.setType(entity.getEntityType() != null ? entity.getEntityType().name() : "UNKNOWN");
                dto.setValue(entity.getEntityValue());
                return dto;
            }).collect(Collectors.toList());

        boolean isProcessed = email.getProcessed() != null && email.getProcessed();
        boolean hasClassification = email.getClassification() != null;
      
        String finalSummary;
        if (hasClassification && email.getClassification().getSummary() != null) {
            finalSummary = email.getClassification().getSummary();
        } else if (isProcessed) {
            finalSummary = "إيميل عادي - لم يتطلب تلخيصاً ذكياً.";
        } else {
            finalSummary = "جاري تحليل الملخص بالذكاء الاصطناعي...";
        }

        return EmailSimpleResponse.builder()
            .gmailId(email.getGmailId())
            .gmailEmail(email.getUser() != null ? email.getUser().getGmailEmail() : null)
            .subject(email.getSubject())
            .fromEmail(email.getFromEmail())
            .snippet(email.getSnippet())
            .receivedAt(email.getReceivedAt() != null ? email.getReceivedAt().toString() : java.time.LocalDateTime.now().toString())
            
            .category(hasClassification && email.getClassification().getCategory() != null 
                    ? email.getClassification().getCategory().name() : "GENERAL")
            
            .priority(hasClassification && email.getClassification().getPriority() != null 
                    ? email.getClassification().getPriority().name() : "NORMAL")
            
            .summary(finalSummary) 
            
            .entities(entityDTOs)
            .build();
        }).collect(Collectors.toList());
    }

    private Email DtoToEntity(EmailRequest request, UserGmail user){
        return Email.builder()
                .gmailId(request.getGmailId())  
                .threadId(request.getThreadId())
                .subject(request.getSubject())
                .fromEmail(request.getFrom())
                .toEmail(request.getTo())
                .snippet(request.getSnippet())
                .labels(extractLabelNames(request.getLabels()))
                .receivedAt(convertToDateTime(request.getInternalDate()))
                .user(user)
                .processed(false).build();
    }

    private LocalDateTime convertToDateTime(String timestamp) {
        try {
            if (timestamp == null || timestamp.isEmpty()) {
                log.warn("Empty timestamp, using current time");
                return LocalDateTime.now();
            }
            long epochMilli = Long.parseLong(timestamp);
            return Instant.ofEpochMilli(epochMilli)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
        } catch (NumberFormatException e) {
            log.error("Invalid timestamp format: {}", timestamp);
            return LocalDateTime.now();  
        }
    }

    private String extractLabelNames(List<EmailRequest.Label> labels) {
        if (labels == null || labels.isEmpty()) {
            return "";
        }
        return labels.stream()
                .map(EmailRequest.Label::getName) 
                .collect(Collectors.joining(","));
    }
}
