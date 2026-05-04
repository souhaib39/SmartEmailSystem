package com.souhaib.SmartEmailSystem.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.souhaib.SmartEmailSystem.Enum.Category;
import com.souhaib.SmartEmailSystem.Enum.Priority;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;


@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClassificationRequest {


    @JsonProperty("gmailId")
    private String gmailId;

    @JsonProperty("category")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @JsonProperty("priority")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;


    @JsonProperty("confidenceScore")
    private BigDecimal confidenceScore;
}
