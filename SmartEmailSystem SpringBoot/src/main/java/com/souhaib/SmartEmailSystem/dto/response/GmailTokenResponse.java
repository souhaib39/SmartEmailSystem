package com.souhaib.SmartEmailSystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GmailTokenResponse {
    private String AccessToken;
    private String RefreshToken;
}
