package com.souhaib.SmartEmailSystem.controller.Auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import com.souhaib.SmartEmailSystem.model.UserGmail;
import com.souhaib.SmartEmailSystem.service.Auth.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
public class PublicController {

    private final AuthService authService;

    @GetMapping("/AllUsersWithGmailTokens")
    public ResponseEntity<List<UserGmail>> getAllUsersWithGmailTokens(){
        return ResponseEntity.ok(authService.getAllUsersWithGmailTokens());
    }


    @GetMapping("/google")
    public ResponseEntity<?> handleGoogleCallback(@RequestParam("code") String code) {
        System.out.println("CODE: " + code);
        return ResponseEntity.ok("OK");
    }

    @GetMapping("/googleLogin")
    public ResponseEntity<?> login(@RequestParam("authorization_code") String code) {
        return ResponseEntity.ok(authService.connectGmail(code));
    }
}
