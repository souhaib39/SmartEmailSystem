package com.souhaib.SmartEmailSystem.repository;

import com.souhaib.SmartEmailSystem.model.UserGmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserGmailRepository extends JpaRepository<UserGmail, Long> {
    Optional<UserGmail> findByGmailEmail(String gmailEmail);
}
