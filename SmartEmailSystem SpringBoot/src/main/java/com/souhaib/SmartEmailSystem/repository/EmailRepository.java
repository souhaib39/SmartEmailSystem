package com.souhaib.SmartEmailSystem.repository;

import com.souhaib.SmartEmailSystem.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailRepository extends JpaRepository<Email,Long> {
    Boolean existsByGmailId(String id);
    Optional<Email> findByGmailId(String gmailId);
    Optional<Email> findByGmailIdAndUser_GmailEmail(String gmailId, String gmailEmail);
}
