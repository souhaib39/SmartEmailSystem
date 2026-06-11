package com.souhaib.SmartEmailSystem.dto.response;

import com.souhaib.SmartEmailSystem.Enum.Category;
import com.souhaib.SmartEmailSystem.Enum.Priority;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmailSimpleResponse{
    String gmailId;      
    String gmailEmail;  
    String subject;       
    String fromEmail;   
    String snippet;     
    String category;  
    String priority; 
    String receivedAt;
    String summary;

    @Builder.Default 
    List<EntityDTO> entities = new ArrayList<>();


     @Data
    public static class EntityDTO {
        String type;
        String value;
    }
}