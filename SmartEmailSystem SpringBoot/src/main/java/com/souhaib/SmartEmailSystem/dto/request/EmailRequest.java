package com.souhaib.SmartEmailSystem.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmailRequest {

    private String gmailEmail;

    private String gmailId;

    private String threadId;

    private String snippet;

    private Long sizeEstimate;

    private String historyId;
    
    private String internalDate;

    private List<Label> labels;

    @JsonProperty("To")
    private String to;

    @JsonProperty("Subject")
    private String subject;

    @JsonProperty("From")
    private String from;

    @Data
    public static class Label {
        private String id;
        private String name;
    }
  
}