package com.synapx.claims.service;

import com.synapx.claims.config.ClaimsConfig;
import com.synapx.claims.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ValidationService {

    private final ClaimsConfig claimsConfig;

    public ValidationService(ClaimsConfig claimsConfig) {
        this.claimsConfig = claimsConfig;
    }

    public List<String> findMissingFields(ExtractedFields fields) {
        List<String> missing = new ArrayList<>();
        Map<String, String> fieldValues = flattenFields(fields);

        for (String fieldName : claimsConfig.getMandatoryFields()) {
            String value = fieldValues.get(fieldName);
            if (value == null || value.isBlank()) {
                missing.add(fieldName);
            }
        }

        return missing;
    }

    private Map<String, String> flattenFields(ExtractedFields fields) {
        Map<String, String> flat = new LinkedHashMap<>();

        PolicyInfo pi = fields.getPolicyInfo();
        if (pi != null) {
            flat.put("policyNumber", pi.getPolicyNumber());
            flat.put("policyholderName", pi.getPolicyholderName());
            flat.put("effectiveDates", pi.getEffectiveDates());
        }

        IncidentInfo ii = fields.getIncidentInfo();
        if (ii != null) {
            flat.put("incidentDate", ii.getDate());
            flat.put("incidentTime", ii.getTime());
            flat.put("incidentLocation", ii.getLocation());
            flat.put("incidentDescription", ii.getDescription());
        }

        InvolvedParties ip = fields.getInvolvedParties();
        if (ip != null) {
            flat.put("claimant", ip.getClaimant());
            flat.put("thirdParties", ip.getThirdParties());
            flat.put("contactDetails", ip.getContactDetails());
        }

        AssetDetails ad = fields.getAssetDetails();
        if (ad != null) {
            flat.put("assetType", ad.getAssetType());
            flat.put("assetId", ad.getAssetId());
            flat.put("estimatedDamage", ad.getEstimatedDamage());
        }

        flat.put("claimType", fields.getClaimType());
        flat.put("attachments", fields.getAttachments());
        flat.put("initialEstimate", fields.getInitialEstimate());

        return flat;
    }
}
