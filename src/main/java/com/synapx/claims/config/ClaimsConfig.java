package com.synapx.claims.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "claims")
public class ClaimsConfig {

    private List<String> mandatoryFields;

    public List<String> getMandatoryFields() { return mandatoryFields; }
    public void setMandatoryFields(List<String> mandatoryFields) { this.mandatoryFields = mandatoryFields; }
}
