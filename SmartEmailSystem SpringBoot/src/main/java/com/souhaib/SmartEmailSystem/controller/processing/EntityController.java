package com.souhaib.SmartEmailSystem.controller.processing;

import com.souhaib.SmartEmailSystem.dto.request.EntityRequest;
import com.souhaib.SmartEmailSystem.model.Entitie;
import com.souhaib.SmartEmailSystem.service.processing.EntityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entity")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EntityController {

    private final EntityService entityService;

    @PostMapping("/webhook")
    public ResponseEntity<List<Entitie>> EntityEmail(@RequestBody EntityRequest entityRequest){
        System.out.println("Received Classification: " + entityRequest);
        return ResponseEntity.ok(entityService.saveEntities(entityRequest));
    }
}
