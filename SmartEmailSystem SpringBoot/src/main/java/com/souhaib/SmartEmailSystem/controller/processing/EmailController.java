package com.souhaib.SmartEmailSystem.controller.processing;


import com.souhaib.SmartEmailSystem.dto.request.EmailRequest;
import com.souhaib.SmartEmailSystem.model.Email;
import com.souhaib.SmartEmailSystem.service.processing.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/webhook")
    public ResponseEntity<Email> receiveEmail(@RequestBody EmailRequest email){
        System.out.println("Received email: " + email);
        return ResponseEntity.ok(emailService.processIncomingEmails(email));
    }
}
