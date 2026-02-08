package com.synapx.claims.service;

import com.synapx.claims.config.ClaimsConfig;
import com.synapx.claims.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidationServiceTest {

    private ValidationService validationService;

    @BeforeEach
    void setUp() {
        ClaimsConfig config = new ClaimsConfig();
        config.setMandatoryFields(List.of(
                "policyNumber", "policyholderName", "effectiveDates",
                "incidentDate", "incidentTime", "incidentLocation", "incidentDescription",
                "claimant", "contactDetails",
                "assetType", "assetId", "estimatedDamage",
                "claimType", "initialEstimate"
        ));
        validationService = new ValidationService(config);
    }

    @Test
    void allFieldsPresent_returnsEmptyList() {
        ExtractedFields fields = buildCompleteFields();
        List<String> missing = validationService.findMissingFields(fields);
        assertTrue(missing.isEmpty(), "Expected no missing fields");
    }

    @Test
    void nullPolicyInfo_reportsMissingPolicyFields() {
        ExtractedFields fields = buildCompleteFields();
        fields.setPolicyInfo(null);

        List<String> missing = validationService.findMissingFields(fields);
        assertTrue(missing.contains("policyNumber"));
        assertTrue(missing.contains("policyholderName"));
        assertTrue(missing.contains("effectiveDates"));
    }

    @Test
    void blankFieldValues_reportedAsMissing() {
        ExtractedFields fields = buildCompleteFields();
        fields.getPolicyInfo().setPolicyNumber("  ");
        fields.getIncidentInfo().setTime("");

        List<String> missing = validationService.findMissingFields(fields);
        assertTrue(missing.contains("policyNumber"));
        assertTrue(missing.contains("incidentTime"));
        assertEquals(2, missing.size());
    }

    @Test
    void nullIncidentInfo_reportsMissingIncidentFields() {
        ExtractedFields fields = buildCompleteFields();
        fields.setIncidentInfo(null);

        List<String> missing = validationService.findMissingFields(fields);
        assertTrue(missing.contains("incidentDate"));
        assertTrue(missing.contains("incidentTime"));
        assertTrue(missing.contains("incidentLocation"));
        assertTrue(missing.contains("incidentDescription"));
    }

    @Test
    void partiallyMissingFields_reportsCorrectSubset() {
        ExtractedFields fields = buildCompleteFields();
        fields.getAssetDetails().setAssetId(null);
        fields.getInvolvedParties().setContactDetails(null);

        List<String> missing = validationService.findMissingFields(fields);
        assertEquals(2, missing.size());
        assertTrue(missing.contains("assetId"));
        assertTrue(missing.contains("contactDetails"));
    }

    @Test
    void allFieldsNull_reportsAllMandatoryFieldsMissing() {
        ExtractedFields fields = new ExtractedFields();

        List<String> missing = validationService.findMissingFields(fields);
        assertEquals(14, missing.size());
    }

    private ExtractedFields buildCompleteFields() {
        ExtractedFields fields = new ExtractedFields();
        fields.setPolicyInfo(new PolicyInfo("POL-123", "John Doe", "01/01/2025 - 12/31/2025"));
        fields.setIncidentInfo(new IncidentInfo("01/10/2025", "3:45 PM", "Springfield, IL", "Minor fender bender"));
        fields.setInvolvedParties(new InvolvedParties("John Doe", "Jane Smith", "(555) 123-4567"));
        fields.setAssetDetails(new AssetDetails("Automobile", "1HGCM82633A004352", "4500.00"));
        fields.setClaimType("collision");
        fields.setAttachments("Photos (3)");
        fields.setInitialEstimate("4500.00");
        return fields;
    }
}
