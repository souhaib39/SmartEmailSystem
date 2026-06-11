package com.souhaib.SmartEmailSystem.repository;

import com.souhaib.SmartEmailSystem.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmailRepository extends JpaRepository<Email,Long> {
    Boolean existsByGmailId(String id);
    Optional<Email> findByGmailId(String gmailId);
    Optional<Email> findByGmailIdAndUser_FirebaseUid(String gmailId, String gmailEmail);
    
   @Query("SELECT DISTINCT e FROM Email e " +
       "LEFT JOIN FETCH e.classification " +
       "LEFT JOIN FETCH e.entities " +
       "LEFT JOIN FETCH e.user " + 
       "WHERE e.user.firebaseUid = :firebaseUid " +
       "ORDER BY e.receivedAt DESC")
   List<Email> findAllByFirebaseUidWithDetails(@Param("firebaseUid") String firebaseUid);
}
