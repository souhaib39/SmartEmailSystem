package com.souhaib.SmartEmailSystem.repository;

import com.souhaib.SmartEmailSystem.model.Classification;

import java.util.Optional;

import com.souhaib.SmartEmailSystem.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ClassificationRepository extends JpaRepository<Classification,Long> {
   Optional<Classification> findByEmail(Email email);
}
