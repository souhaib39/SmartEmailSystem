package com.souhaib.SmartEmailSystem.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class SummaryRequest {

    @JsonProperty("gmailId")
    private String gmailId;

    @JsonProperty("summary")
    private String summary;

}
