package com.souhaib.SmartEmailSystem.controller.processing;

import com.souhaib.SmartEmailSystem.dto.request.ClassificationRequest;
import com.souhaib.SmartEmailSystem.model.Classification;
import com.souhaib.SmartEmailSystem.service.processing.ClassificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/Classification")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ClassificationController{

    private final ClassificationService classificationService;

    @PostMapping("/webhook")
    public ResponseEntity<Classification> classifyEmail(@RequestBody ClassificationRequest classificationRequest){
        System.out.println("Received Classification: " + classificationRequest);
        return ResponseEntity.ok(classificationService.classifyEmail(classificationRequest));
    }
}
