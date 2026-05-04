package com.souhaib.SmartEmailSystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserGmailResponse {
    private String userId;
    private String gmailEmail;
    private String encryptedRefreshToken;
    private String lastHistoryId;
}
