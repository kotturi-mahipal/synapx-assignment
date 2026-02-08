package com.synapx.claims.service;

import com.synapx.claims.config.RoutingConfig;
import com.synapx.claims.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RoutingService {

    private static final Logger log = LoggerFactory.getLogger(RoutingService.class);

    private final RoutingConfig routingConfig;

    public RoutingService(RoutingConfig routingConfig) {
        this.routingConfig = routingConfig;
    }

    public ClaimResult route(ExtractedFields fields, List<String> missingFields) {
        String reasoning;
        RoutingDecision decision;

        // Priority 1: Investigation Flag — fraud keywords in description
        List<String> matchedKeywords = findFraudKeywords(fields);
        if (!matchedKeywords.isEmpty()) {
            decision = RoutingDecision.INVESTIGATION_FLAG;
            reasoning = "Incident description contains suspicious keywords: "
                    + matchedKeywords.stream().map(k -> "\"" + k + "\"").collect(Collectors.joining(", "))
                    + ". Claim flagged for investigation.";
        }
        // Priority 2: Specialist Queue — injury claim type
        else if (isSpecialistClaimType(fields)) {
            decision = RoutingDecision.SPECIALIST_QUEUE;
            reasoning = "Claim type '" + fields.getClaimType()
                    + "' requires specialist handling for injury assessment and medical review.";
        }
        // Priority 3: Manual Review — missing mandatory fields
        else if (!missingFields.isEmpty()) {
            decision = RoutingDecision.MANUAL_REVIEW;
            reasoning = "Missing mandatory fields: "
                    + String.join(", ", missingFields)
                    + ". Manual review required to obtain missing information before processing.";
        }
        // Priority 4: Fast-track — damage below threshold
        else if (isDamageBelowThreshold(fields)) {
            double damage = parseDamageAmount(fields);
            decision = RoutingDecision.FAST_TRACK;
            reasoning = String.format("Estimated damage $%,.2f is below the $%,.0f fast-track threshold. "
                            + "All mandatory fields present. No fraud indicators detected. Eligible for fast-track processing.",
                    damage, routingConfig.getFastTrackThreshold());
        }
        // Default: Manual Review — damage above threshold
        else {
            double damage = parseDamageAmount(fields);
            decision = RoutingDecision.MANUAL_REVIEW;
            reasoning = String.format("Estimated damage $%,.2f exceeds the $%,.0f fast-track threshold. "
                            + "Standard manual review process applies.",
                    damage, routingConfig.getFastTrackThreshold());
        }

        log.info("Routing decision: {} — {}", decision.getDisplayName(), reasoning);
        return new ClaimResult(fields, missingFields, decision.getDisplayName(), reasoning);
    }

    private List<String> findFraudKeywords(ExtractedFields fields) {
        String description = Optional.ofNullable(fields.getIncidentInfo())
                .map(IncidentInfo::getDescription)
                .orElse("")
                .toLowerCase();

        return routingConfig.getFraudKeywords().stream()
                .filter(keyword -> description.contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    private boolean isSpecialistClaimType(ExtractedFields fields) {
        String claimType = Optional.ofNullable(fields.getClaimType())
                .orElse("")
                .toLowerCase();

        return routingConfig.getSpecialistClaimTypes().stream()
                .anyMatch(type -> claimType.contains(type.toLowerCase()));
    }

    private boolean isDamageBelowThreshold(ExtractedFields fields) {
        double damage = parseDamageAmount(fields);
        return damage > 0 && damage < routingConfig.getFastTrackThreshold();
    }

    private double parseDamageAmount(ExtractedFields fields) {
        String estimate = Optional.ofNullable(fields.getAssetDetails())
                .map(AssetDetails::getEstimatedDamage)
                .orElse("0");

        try {
            return Double.parseDouble(estimate.replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
