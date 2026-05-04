package com.souhaib.SmartEmailSystem.service.processing;

import com.souhaib.SmartEmailSystem.dto.request.EntityRequest;
import com.souhaib.SmartEmailSystem.dto.request.EntityRequest.EntityDto;
import com.souhaib.SmartEmailSystem.Enum.EntityType;
import com.souhaib.SmartEmailSystem.model.Email;
import com.souhaib.SmartEmailSystem.model.Entitie;
import com.souhaib.SmartEmailSystem.repository.EmailRepository;
import com.souhaib.SmartEmailSystem.repository.EntityRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EntityService {

    private final EmailRepository emailRepository;
    private final EntityRepository entityRepository;

    @Transactional
    public List<Entitie> saveEntities(EntityRequest request) {

        // 1. Find email
        Email email = emailRepository.findByGmailId(request.getGmailId())
                .orElseThrow(() -> new RuntimeException("Email not found: " + request.getGmailId()));

        // 2. Delete old entities (if any)
        List<Entitie> existing = entityRepository.findByEmail(email);
        if (!existing.isEmpty()) {
            log.info("Deleting {} old entities for: {}", existing.size(), request.getGmailId());
            entityRepository.deleteByEmail(email);
        }

        // 3. Save new entities
        List<Entitie> savedEntities = request.getEntities().stream()
                .map(dto -> mapToEntity(dto, email))
                .map(entityRepository::save)
                .collect(Collectors.toList());

        log.info("Saved {} new entities for: {}", savedEntities.size(), request.getGmailId());
        return savedEntities;
    }

    private Entitie mapToEntity(EntityDto dto, Email email) {
        return Entitie.builder()
                .entityType(parseEntityType(dto.getType()))
                .entityValue(dto.getText())
                .startPosition(dto.getStart())
                .endPosition(dto.getEnd())
                .normalizedValue(normalizeValue(dto.getText(), dto.getType()))
                .sourceText(dto.getSource())
                .email(email)
                .build();
    }

    private EntityType parseEntityType(String type) {
        try {
            return EntityType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Unknown entity type: {}, using UNKNOWN", type);
            return EntityType.UNKNOWN;
        }
    }

    private String normalizeValue(String text, String type) {
        // TODO: implement normalization logic
        return text.toLowerCase().trim();
    }
}
