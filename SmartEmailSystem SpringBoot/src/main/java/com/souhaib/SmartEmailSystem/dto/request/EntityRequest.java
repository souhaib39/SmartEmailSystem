package com.souhaib.SmartEmailSystem.dto.request;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EntityRequest {

    @JsonProperty("gmailId")
    private String gmailId;

    @JsonProperty("entities")
    private List<EntityDto> entities;

    @Data
    public static class EntityDto {

        @JsonProperty("text")
        private String text;

        @JsonProperty("type")
        private String type;

        @JsonProperty("start")
        private Integer start;

        @JsonProperty("end")
        private Integer end;

        @JsonProperty("source")
        private String source;
    }
}