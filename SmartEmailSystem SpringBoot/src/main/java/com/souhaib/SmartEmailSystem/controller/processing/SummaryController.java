package com.souhaib.SmartEmailSystem.controller.processing;

import com.souhaib.SmartEmailSystem.dto.request.SummaryRequest;
import com.souhaib.SmartEmailSystem.model.Classification;
import com.souhaib.SmartEmailSystem.service.processing.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SummaryController {

    private final SummaryService summaryService;

    @PostMapping("/webhook")
    public ResponseEntity<Classification> classifyEmail(@RequestBody SummaryRequest summaryRequest){
        System.out.println("Received Summary: " + summaryRequest);
        return ResponseEntity.ok(summaryService.SummaryEmail(summaryRequest));
    }
}