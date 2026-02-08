package com.synapx.claims.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.synapx.claims.model.ClaimResult;
import com.synapx.claims.service.ClaimsOrchestrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ClaimsWebController {

    private static final Logger log = LoggerFactory.getLogger(ClaimsWebController.class);

    private final ClaimsOrchestrationService orchestrationService;
    private final ObjectMapper objectMapper;

    public ClaimsWebController(ClaimsOrchestrationService orchestrationService,
                                ObjectMapper objectMapper) {
        this.orchestrationService = orchestrationService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/")
    public String showUploadForm(@RequestParam(value = "error", required = false) String error,
                                  Model model) {
        if (error != null && !error.isBlank()) {
            model.addAttribute("error", error);
        }
        return "index";
    }

    @PostMapping("/upload")
    public String processUpload(@RequestParam("file") MultipartFile file, Model model) {
        if (file.isEmpty()) {
            model.addAttribute("error", "Please select a file to upload.");
            return "index";
        }

        try {
            ClaimResult result = orchestrationService.processClaim(file);
            model.addAttribute("result", result);
            model.addAttribute("resultJson",
                    objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
            model.addAttribute("fileName", file.getOriginalFilename());
            return "result";
        } catch (Exception e) {
            log.error("Error processing claim", e);
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }
}
