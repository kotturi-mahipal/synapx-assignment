package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InvolvedParties {

    private String claimant;
    private String thirdParties;
    private String contactDetails;

    public InvolvedParties() {}

    public InvolvedParties(String claimant, String thirdParties, String contactDetails) {
        this.claimant = claimant;
        this.thirdParties = thirdParties;
        this.contactDetails = contactDetails;
    }

    public String getClaimant() { return claimant; }
    public void setClaimant(String claimant) { this.claimant = claimant; }

    public String getThirdParties() { return thirdParties; }
    public void setThirdParties(String thirdParties) { this.thirdParties = thirdParties; }

    public String getContactDetails() { return contactDetails; }
    public void setContactDetails(String contactDetails) { this.contactDetails = contactDetails; }
}
