package com.souhaib.SmartEmailSystem.repository;

import com.souhaib.SmartEmailSystem.model.Email;
import com.souhaib.SmartEmailSystem.model.Entitie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntityRepository extends JpaRepository<Entitie,Long> {
    List<Entitie> findByEmail(Email email);

    void deleteByEmail(Email email);

    boolean existsByEmail(Email email);
}
