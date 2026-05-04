package com.souhaib.SmartEmailSystem.service.processing;

import com.souhaib.SmartEmailSystem.dto.request.EmailRequest;
import com.souhaib.SmartEmailSystem.exception.Auth.UserNotFoundException;
import com.souhaib.SmartEmailSystem.model.Email;
import com.souhaib.SmartEmailSystem.model.UserGmail;
import com.souhaib.SmartEmailSystem.repository.EmailRepository;
import com.souhaib.SmartEmailSystem.repository.UserGmailRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.beans.Transient;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final UserGmailRepository userGmailRepository;
    private final EmailRepository emailRepository;

    @Transient
    public Email processIncomingEmails(EmailRequest emailRequest) {

        log.debug("Processing incoming email: {}", emailRequest.getGmailId());

        UserGmail user = userGmailRepository.findByGmailEmail(emailRequest.getGmailEmail())
            .orElseThrow(() -> {
                log.warn("User not found: {}", emailRequest.getGmailEmail());
                return new UserNotFoundException(emailRequest.getGmailEmail());
            });

       return emailRepository.findByGmailIdAndUser_GmailEmail(emailRequest.getGmailId(), emailRequest.getGmailEmail())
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
