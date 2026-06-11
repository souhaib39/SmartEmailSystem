package com.souhaib.SmartEmailSystem.controller.Auth;

import com.souhaib.SmartEmailSystem.config.CryptoConfig;
import com.souhaib.SmartEmailSystem.model.UserGmail;
import com.souhaib.SmartEmailSystem.service.Auth.AuthService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.souhaib.SmartEmailSystem.dto.request.LasthistoryRequest;

import java.util.Map;
import java.util.List;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    private final CryptoConfig cryptoConfig;
    

    // Google OAuth Callback =>  GET 
    @GetMapping("/google/test")
    public ResponseEntity<?> handleGoogleCallbackTest(@RequestParam("code") String code) { 
        System.out.println("CODE: " + code);
        return ResponseEntity.ok(code);
    }
     
    @GetMapping("/google")
    public ResponseEntity<?> handleGoogleCallback( @RequestParam("code") String code,@RequestParam(value = "uid") String uid) {
        System.out.println("CODE: " + code );
        return ResponseEntity.ok(authService.connectGmail(code, uid));
    }
    
    @GetMapping("/AllUsersWithGmailTokens")
    public ResponseEntity<List<UserGmail>> getAllUsersWithGmailTokens(){
        return ResponseEntity.ok(authService.getAllUsersWithGmailTokens());
    }

        

    @PostMapping("/decrypt")
    public Map<String, String> decryptToken(@RequestBody Map<String, String> body) throws Exception {
        String encrypted = body.get("encrypted");
        String decrypted = cryptoConfig.cryptoUtil().decrypt(encrypted);
        return Map.of("decrypted", decrypted);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<Map<String, String>> refreshAccessToken(@RequestBody Map<String, String> body) throws Exception {
        String refreshToken = body.get("refresh_token");
        String accessToken = authService.getAccessToken(refreshToken);
        return ResponseEntity.ok(Map.of("access_token", accessToken));
    }

    @PostMapping("/update-last-history")
    public ResponseEntity<UserGmail> UpdateLastHistoryId(@RequestBody LasthistoryRequest request) {
        return ResponseEntity.ok(authService.updateLastHistoryId(request));
    }
    

}
