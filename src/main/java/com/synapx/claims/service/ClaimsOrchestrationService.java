package com.synapx.claims.service;

import com.synapx.claims.model.ClaimResult;
import com.synapx.claims.model.ExtractedFields;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ClaimsOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(ClaimsOrchestrationService.class);

    private final PdfExtractionService pdfExtractionService;
    private final GeminiFieldExtractionService geminiService;
    private final ValidationService validationService;
    private final RoutingService routingService;

    public ClaimsOrchestrationService(PdfExtractionService pdfExtractionService,
                                       GeminiFieldExtractionService geminiService,
                                       ValidationService validationService,
                                       RoutingService routingService) {
        this.pdfExtractionService = pdfExtractionService;
        this.geminiService = geminiService;
        this.validationService = validationService;
        this.routingService = routingService;
    }

    public ClaimResult processClaim(MultipartFile file) {
        log.info("Processing claim from file: {}", file.getOriginalFilename());

        // Step 1: Extract raw text from PDF/TXT
        String rawText = pdfExtractionService.extractText(file);
        log.info("Extracted {} characters of text from document", rawText.length());

        // Step 2: Send to Gemini for structured field extraction
        ExtractedFields fields = geminiService.extractFields(rawText);
        log.info("Successfully extracted structured fields via Gemini");

        // Step 3: Validate mandatory fields
        List<String> missingFields = validationService.findMissingFields(fields);
        if (!missingFields.isEmpty()) {
            log.info("Found {} missing mandatory fields: {}", missingFields.size(), missingFields);
        }

        // Step 4: Apply routing rules and return result
        return routingService.route(fields, missingFields);
    }
}
