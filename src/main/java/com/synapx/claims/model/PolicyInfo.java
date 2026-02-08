package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PolicyInfo {

    private String policyNumber;
    private String policyholderName;
    private String effectiveDates;

    public PolicyInfo() {}

    public PolicyInfo(String policyNumber, String policyholderName, String effectiveDates) {
        this.policyNumber = policyNumber;
        this.policyholderName = policyholderName;
        this.effectiveDates = effectiveDates;
    }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public String getPolicyholderName() { return policyholderName; }
    public void setPolicyholderName(String policyholderName) { this.policyholderName = policyholderName; }

    public String getEffectiveDates() { return effectiveDates; }
    public void setEffectiveDates(String effectiveDates) { this.effectiveDates = effectiveDates; }
}
