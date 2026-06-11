package com.souhaib.SmartEmailSystem.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.souhaib.SmartEmailSystem.dto.response.EmailSimpleResponse;
import com.souhaib.SmartEmailSystem.service.processing.EmailService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/emails")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ApiMobileController {
     
    private final EmailService emailService;

    @GetMapping("/list")
    public ResponseEntity<List<EmailSimpleResponse>> getEmailsFlow(@RequestParam("uid") String uid) {
        List<EmailSimpleResponse> emails = emailService.getSimpleEmails(uid);
        return ResponseEntity.ok(emails);
    }

}
