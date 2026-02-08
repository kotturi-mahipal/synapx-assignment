package com.synapx.claims.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "claims.routing")
public class RoutingConfig {

    private double fastTrackThreshold;
    private List<String> fraudKeywords;
    private List<String> specialistClaimTypes;

    public double getFastTrackThreshold() { return fastTrackThreshold; }
    public void setFastTrackThreshold(double fastTrackThreshold) { this.fastTrackThreshold = fastTrackThreshold; }

    public List<String> getFraudKeywords() { return fraudKeywords; }
    public void setFraudKeywords(List<String> fraudKeywords) { this.fraudKeywords = fraudKeywords; }

    public List<String> getSpecialistClaimTypes() { return specialistClaimTypes; }
    public void setSpecialistClaimTypes(List<String> specialistClaimTypes) { this.specialistClaimTypes = specialistClaimTypes; }
}
