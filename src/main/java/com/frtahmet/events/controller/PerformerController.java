package com.frtahmet.events.controller;

import com.frtahmet.events.dto.request.PerformerRequest;
import com.frtahmet.events.dto.response.PerformerResponse;
import com.frtahmet.events.service.PerformerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performers")
@RequiredArgsConstructor
public class PerformerController {

    private final PerformerService performerService;

    @GetMapping
    public List<PerformerResponse> getAllPerformers() {
        return performerService.getAllPerformers();
    }

    @GetMapping("/{id}")
    public PerformerResponse getPerformerById(@PathVariable Long id) {
        return performerService.getPerformerById(id);
    }

    @PostMapping
    public ResponseEntity<PerformerResponse> createPerformer(@Valid @RequestBody PerformerRequest performerRequest) {
        PerformerResponse performerResponse = performerService.createPerformer(performerRequest);
        return ResponseEntity.status(201).body(performerResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PerformerResponse> updatePerformer(@PathVariable Long id,
                                                             @Valid @RequestBody PerformerRequest performerRequest) {
        PerformerResponse performerResponse = performerService.updatePerformer(id, performerRequest);
        return  ResponseEntity.status(200).body(performerResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerformer(@PathVariable Long id) {
        performerService.deletePerformer(id);
        return ResponseEntity.noContent().build();
    }
}
