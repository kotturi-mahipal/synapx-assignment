package com.synapx.claims.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.synapx.claims.exception.GeminiApiException;
import com.synapx.claims.model.ExtractedFields;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class GeminiFieldExtractionService {

    private static final Logger log = LoggerFactory.getLogger(GeminiFieldExtractionService.class);

    private final ObjectMapper objectMapper;
    private final Client client;

    public GeminiFieldExtractionService(ObjectMapper objectMapper, Client client) {
        this.objectMapper = objectMapper;
        this.client = client;
    }

    public ExtractedFields extractFields(String rawText) {
        try {
            log.info("Calling Gemini API via SDK for field extraction...");

            String prompt = buildExtractionPrompt(rawText);

            GenerateContentResponse response = client.models.generateContent(
                    "gemini-2.5-flash", // Using a consistent model version
                    prompt,
                    null);

            String generatedText = response.text();

            if (generatedText == null || generatedText.isBlank()) {
                throw new GeminiApiException("Empty text in Gemini response");
            }

            log.info("Gemini returned extracted fields successfully");
            log.debug("Gemini response: {}", generatedText);

            return parseGeminiResponse(generatedText);

        } catch (Exception e) {
            log.error("Failed to extract fields via Gemini SDK", e);
            throw new GeminiApiException("Failed to extract fields from document: " + e.getMessage(), e);
        }
    }

    private String buildExtractionPrompt(String rawText) {
        return """
                You are an insurance claims processing assistant. Analyze the following FNOL \
                (First Notice of Loss) document and extract structured information.

                Return ONLY a valid JSON object with exactly this structure (no markdown, no \
                code fences, no extra text):
                {
                  "policyInfo": {
                    "policyNumber": "string or null",
                    "policyholderName": "string or null",
                    "effectiveDates": "string or null"
                  },
                  "incidentInfo": {
                    "date": "string or null",
                    "time": "string or null",
                    "location": "string or null",
                    "description": "string or null"
                  },
                  "involvedParties": {
                    "claimant": "string or null",
                    "thirdParties": "string or null",
                    "contactDetails": "string or null"
                  },
                  "assetDetails": {
                    "assetType": "string or null",
                    "assetId": "string or null",
                    "estimatedDamage": "string or null"
                  },
                  "claimType": "string or null",
                  "attachments": "string or null",
                  "initialEstimate": "string or null"
                }

                Rules:
                - If a field is not found in the document, set it to null.
                - For estimatedDamage and initialEstimate, extract numeric values as strings \
                (e.g., "15000.00"). Remove currency symbols but keep decimal points.
                - For claimType, classify as one of: "collision", "comprehensive", "liability", \
                "injury", "property damage", "theft", or "other".
                - For assetId, use the VIN, plate number, or other unique identifier.
                - For assetType, use "automobile", "property", or as specified in the document.
                - For effectiveDates, combine start and end dates if both are present.
                - For contactDetails, include all phone numbers and email addresses found.
                - For thirdParties, list all non-claimant parties involved.

                FNOL Document Text:
                ---
                %s
                ---
                """.formatted(rawText);
    }

    private ExtractedFields parseGeminiResponse(String text) throws IOException {
        // Strip markdown code fences if present (fallback)
        text = text.strip();
        if (text.startsWith("```json")) {
            text = text.substring(7);
        } else if (text.startsWith("```")) {
            text = text.substring(3);
        }
        if (text.endsWith("```")) {
            text = text.substring(0, text.length() - 3);
        }

        return objectMapper.readValue(text.strip(), ExtractedFields.class);
    }
}
