package com.souhaib.SmartEmailSystem.service.Auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.souhaib.SmartEmailSystem.dto.request.LasthistoryRequest;
import com.souhaib.SmartEmailSystem.dto.response.GmailProfile;
import com.souhaib.SmartEmailSystem.dto.response.GmailTokenResponse;
import com.souhaib.SmartEmailSystem.exception.*;
import com.souhaib.SmartEmailSystem.exception.Auth.EncryptionException;
import com.souhaib.SmartEmailSystem.exception.Auth.GoogleAuthException;
import com.souhaib.SmartEmailSystem.exception.Auth.ProfileFetchException;
import com.souhaib.SmartEmailSystem.exception.Auth.TokenExchangeException;
import com.souhaib.SmartEmailSystem.exception.Auth.UserNotFoundException;
import com.souhaib.SmartEmailSystem.model.UserGmail;
import com.souhaib.SmartEmailSystem.repository.UserGmailRepository;
import com.souhaib.SmartEmailSystem.security.CryptoUtil;
import com.souhaib.SmartEmailSystem.security.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserGmailRepository userGmailRepository;
    private final CryptoUtil cryptoUtil;
    private final JwtUtil jwtUtil;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${google.client-id}")
    private String googleClientId;

    @Value("${google.client-secret}")
    private String googleClientSecret;

    @Value("${google.redirect-uri}")
    private String redirectUri;

    
    public String connectGmail(String request) {
        log.info("Starting Gmail OAuth flow");

        try {
            // 1. Exchange authorization_code for tokens
            GmailTokenResponse tokenResponse = exchangeAuthCodeForTokens(
                request
            );

            // 2. Get Gmail profile (historyId)
            GmailProfile profile = getProfile(tokenResponse.getAccessToken());
            log.info("Retrieved profile for email: {}", maskEmail(profile.getEmailAddress()));

            // 3. Save refresh_token and historyId
            storeUserGmailData(
                tokenResponse.getRefreshToken(),
                profile.getHistoryId(),
                profile.getEmailAddress()
            );

            // 4. Generate JWT
            String jwt = jwtUtil.generateToken(profile.getEmailAddress());
            log.info("Generated JWT for user: {}", maskEmail(profile.getEmailAddress()));

            return jwt;

        } catch (SmartEmailException e) { 
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error in Gmail OAuth flow", e);
            throw new GoogleAuthException("Failed to complete Gmail authentication");
        }
    }

    private GmailTokenResponse exchangeAuthCodeForTokens(String authorizationCode) {
        log.debug("Exchanging auth code with Google OAuth");

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("code", authorizationCode);
            body.add("client_id", googleClientId);
            body.add("client_secret", googleClientSecret);
            body.add("redirect_uri", redirectUri);
            body.add("grant_type", "authorization_code");

            HttpEntity<MultiValueMap<String, String>> request = 
                new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                "https://oauth2.googleapis.com/token",
                request,
                Map.class
            );

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                throw new TokenExchangeException("Invalid response from Google OAuth");
            }

            String accessToken = (String) response.getBody().get("access_token");
            String refreshToken = (String) response.getBody().get("refresh_token");

            if (accessToken == null) {
                throw new TokenExchangeException("Access token not received");
            }

            // ✅ camelCase في Builder
            return GmailTokenResponse.builder()
                    .AccessToken(accessToken)     
                    .RefreshToken(refreshToken)    
                    .build();

        } catch (HttpClientErrorException e) {
            throw new TokenExchangeException("Invalid authorization code or expired");
        } catch (ResourceAccessException e) {
            throw new TokenExchangeException("Unable to connect to Google services");
        } catch (Exception e) {
            throw new TokenExchangeException("Token exchange failed: " + e.getMessage());
        }
    }

    private GmailProfile getProfile(String accessToken) {
        log.debug("Fetching Gmail profile");

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<GmailProfile> response = restTemplate.exchange(
                "https://gmail.googleapis.com/gmail/v1/users/me/profile",
                HttpMethod.GET,
                entity,
                GmailProfile.class
            );

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                throw new ProfileFetchException("Failed to fetch Gmail profile");
            }

            return response.getBody();

        } catch (RestClientException e) {
            throw new ProfileFetchException("Gmail API error: " + e.getMessage());
        }
    }

    private void storeUserGmailData(String refreshToken, String historyId, String gmailEmail) {
        log.debug("Storing Gmail data for: {}", maskEmail(gmailEmail));

        try {
            String encryptedToken = cryptoUtil.encrypt(refreshToken);

            UserGmail userGmail = userGmailRepository.findByGmailEmail(gmailEmail)
                .map(existing -> {
                    log.debug("Updating existing user");
                    existing.setEncryptedRefreshToken(encryptedToken);
                    existing.setLastHistoryId(historyId);
                    existing.setUpdatedAt(LocalDateTime.now());
                    return existing;
                })
                .orElseGet(() -> {
                    log.info("Creating new user: {}", maskEmail(gmailEmail));
                    return UserGmail.builder()
                        .gmailEmail(gmailEmail)
                        .encryptedRefreshToken(encryptedToken)
                        .lastHistoryId(historyId)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();
                });

            userGmailRepository.save(userGmail);
            log.info("UserGmail data saved successfully");

        } catch (Exception e) {
            log.error("Failed to store Gmail data for: {}", maskEmail(gmailEmail), e);
            throw new EncryptionException("Failed to secure user data");
        }
    }

    public String getAccessToken(String refreshToken) {
        log.debug("Refreshing access token");

        try {
            Map<String, String> body = new HashMap<>();
            body.put("client_id", googleClientId);
            body.put("client_secret", googleClientSecret);
            body.put("refresh_token", refreshToken);
            body.put("grant_type", "refresh_token");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                "https://oauth2.googleapis.com/token",
                request,
                String.class
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new TokenExchangeException("Failed to refresh access token");
            }

            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            return jsonNode.get("access_token").asText();

        } catch (Exception e) {
            throw new TokenExchangeException("Token refresh failed: " + e.getMessage());
        }
    }

    public List<UserGmail> getAllUsersWithGmailTokens() {
        return userGmailRepository.findAll();
    }

    public UserGmail updateLastHistoryId(LasthistoryRequest request) {
        UserGmail user = userGmailRepository.findByGmailEmail(request.getGmailEmail())
            .orElseThrow(() -> new UserNotFoundException(request.getGmailEmail()));

        user.setLastHistoryId(request.getLastHistoryId());
        user.setUpdatedAt(LocalDateTime.now());

        return userGmailRepository.save(user);
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] parts = email.split("@");
        return parts[0].substring(0, Math.min(2, parts[0].length())) + "***@" + parts[1];
    }
}