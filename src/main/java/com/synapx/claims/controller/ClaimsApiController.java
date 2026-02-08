package com.synapx.claims.controller;

import com.synapx.claims.model.ClaimResult;
import com.synapx.claims.service.ClaimsOrchestrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/claims")
public class ClaimsApiController {

    private final ClaimsOrchestrationService orchestrationService;

    public ClaimsApiController(ClaimsOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @PostMapping("/process")
    public ResponseEntity<ClaimResult> processClaim(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        ClaimResult result = orchestrationService.processClaim(file);
        return ResponseEntity.ok(result);
    }
}
