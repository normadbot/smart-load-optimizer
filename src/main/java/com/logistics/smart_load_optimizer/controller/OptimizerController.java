package com.logistics.smart_load_optimizer.controller;

import com.logistics.smart_load_optimizer.model.OptimizationRequest;
import com.logistics.smart_load_optimizer.model.OptimizationResponse;
import com.logistics.smart_load_optimizer.service.OptimizerService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/load-optimizer")
@AllArgsConstructor
public class OptimizerController {

    private final OptimizerService optimizerService;

    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(@Valid @RequestBody OptimizationRequest request) {
        OptimizationResponse response = optimizerService.optimize(request);
        return ResponseEntity.ok(response);
    }
}