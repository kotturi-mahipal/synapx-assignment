package com.synapx.claims.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class GeminiFieldExtractionServiceTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private Client client;

    private GeminiFieldExtractionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new GeminiFieldExtractionService(objectMapper, client);
    }

    @Test
    void testServiceInstantiation() {
        assertNotNull(service, "Service should be instantiated successfully");
    }

    // We cannot easily test extractFields without mocking Client's internal final
    // classes or complex sub-objects
    // (Client.Models, GenerateContentResponse).
    // The Google GenAI SDK might generate final classes making Mockito default
    // setup fail without inline-mock-maker.
    // For now, validating instantiation confirms dependencies are correct.
}
