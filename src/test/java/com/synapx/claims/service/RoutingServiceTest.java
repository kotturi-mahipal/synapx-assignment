package com.synapx.claims.service;

import com.synapx.claims.config.RoutingConfig;
import com.synapx.claims.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoutingServiceTest {

    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        RoutingConfig config = new RoutingConfig();
        config.setFastTrackThreshold(25000);
        config.setFraudKeywords(List.of("fraud", "inconsistent", "staged", "suspicious", "fabricated"));
        config.setSpecialistClaimTypes(List.of("injury", "bodily injury", "personal injury"));
        routingService = new RoutingService(config);
    }

    @Test
    void lowDamage_allFieldsPresent_routesToFastTrack() {
        ExtractedFields fields = buildCompleteFields("4500.00", "collision",
                "Minor fender bender in parking lot");

        ClaimResult result = routingService.route(fields, Collections.emptyList());
        assertEquals("Fast-track", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("below"));
    }

    @Test
    void highDamage_allFieldsPresent_routesToManualReview() {
        ExtractedFields fields = buildCompleteFields("50000.00", "collision",
                "Major collision on the highway");

        ClaimResult result = routingService.route(fields, Collections.emptyList());
        assertEquals("Manual Review", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("exceeds"));
    }

    @Test
    void missingFields_routesToManualReview() {
        ExtractedFields fields = buildCompleteFields("4500.00", "collision",
                "Minor accident");

        List<String> missing = List.of("incidentTime", "contactDetails");
        ClaimResult result = routingService.route(fields, missing);
        assertEquals("Manual Review", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("Missing mandatory fields"));
    }

    @Test
    void fraudKeywordsInDescription_routesToInvestigation() {
        ExtractedFields fields = buildCompleteFields("18500.00", "collision",
                "Witness accounts are inconsistent with claimant's version. Damage appears staged.");

        ClaimResult result = routingService.route(fields, Collections.emptyList());
        assertEquals("Investigation Flag", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("inconsistent"));
        assertTrue(result.getReasoning().contains("staged"));
    }

    @Test
    void injuryClaimType_routesToSpecialistQueue() {
        ExtractedFields fields = buildCompleteFields("12000.00", "injury",
                "Rear-ended while stopped in traffic. Driver sustained whiplash.");

        ClaimResult result = routingService.route(fields, Collections.emptyList());
        assertEquals("Specialist Queue", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("injury"));
    }

    @Test
    void fraudTakesPriorityOverInjury() {
        ExtractedFields fields = buildCompleteFields("18500.00", "injury",
                "Claim appears staged and witness accounts are inconsistent.");

        ClaimResult result = routingService.route(fields, Collections.emptyList());
        assertEquals("Investigation Flag", result.getRecommendedRoute());
    }

    @Test
    void injuryTakesPriorityOverMissingFields() {
        ExtractedFields fields = buildCompleteFields("12000.00", "injury",
                "Driver was injured in the accident.");

        List<String> missing = List.of("incidentTime");
        ClaimResult result = routingService.route(fields, missing);
        assertEquals("Specialist Queue", result.getRecommendedRoute());
    }

    @Test
    void missingFieldsTakesPriorityOverFastTrack() {
        ExtractedFields fields = buildCompleteFields("4500.00", "collision",
                "Minor accident in parking lot.");

        List<String> missing = List.of("assetId");
        ClaimResult result = routingService.route(fields, missing);
        assertEquals("Manual Review", result.getRecommendedRoute());
    }

    @Test
    void zeroDamage_noFlags_routesToManualReview() {
        ExtractedFields fields = buildCompleteFields("0", "collision",
                "Vehicle damage not yet assessed");

        ClaimResult result = routingService.route(fields, Collections.emptyList());
        assertEquals("Manual Review", result.getRecommendedRoute());
    }

    @Test
    void fraudKeywordsCaseInsensitive() {
        ExtractedFields fields = buildCompleteFields("10000.00", "collision",
                "This claim seems SUSPICIOUS based on evidence.");

        ClaimResult result = routingService.route(fields, Collections.emptyList());
        assertEquals("Investigation Flag", result.getRecommendedRoute());
    }

    private ExtractedFields buildCompleteFields(String estimatedDamage, String claimType,
                                                 String description) {
        ExtractedFields fields = new ExtractedFields();
        fields.setPolicyInfo(new PolicyInfo("POL-123", "John Doe", "01/01/2025 - 12/31/2025"));
        fields.setIncidentInfo(new IncidentInfo("01/10/2025", "3:45 PM", "Springfield, IL", description));
        fields.setInvolvedParties(new InvolvedParties("John Doe", "Jane Smith", "(555) 123-4567"));
        fields.setAssetDetails(new AssetDetails("Automobile", "1HGCM82633A004352", estimatedDamage));
        fields.setClaimType(claimType);
        fields.setAttachments("Photos (3)");
        fields.setInitialEstimate(estimatedDamage);
        return fields;
    }
}
