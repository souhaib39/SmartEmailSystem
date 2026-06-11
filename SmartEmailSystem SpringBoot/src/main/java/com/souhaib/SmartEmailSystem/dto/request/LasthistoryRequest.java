package com.souhaib.SmartEmailSystem.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.auto.value.AutoValue.Builder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class LasthistoryRequest {

    @JsonProperty("uid")
    private String uid;

    @JsonProperty("lastHistoryId")
    private String lastHistoryId;
}
