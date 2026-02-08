package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExtractedFields {

    private PolicyInfo policyInfo;
    private IncidentInfo incidentInfo;
    private InvolvedParties involvedParties;
    private AssetDetails assetDetails;
    private String claimType;
    private String attachments;
    private String initialEstimate;

    public ExtractedFields() {}

    public PolicyInfo getPolicyInfo() { return policyInfo; }
    public void setPolicyInfo(PolicyInfo policyInfo) { this.policyInfo = policyInfo; }

    public IncidentInfo getIncidentInfo() { return incidentInfo; }
    public void setIncidentInfo(IncidentInfo incidentInfo) { this.incidentInfo = incidentInfo; }

    public InvolvedParties getInvolvedParties() { return involvedParties; }
    public void setInvolvedParties(InvolvedParties involvedParties) { this.involvedParties = involvedParties; }

    public AssetDetails getAssetDetails() { return assetDetails; }
    public void setAssetDetails(AssetDetails assetDetails) { this.assetDetails = assetDetails; }

    public String getClaimType() { return claimType; }
    public void setClaimType(String claimType) { this.claimType = claimType; }

    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }

    public String getInitialEstimate() { return initialEstimate; }
    public void setInitialEstimate(String initialEstimate) { this.initialEstimate = initialEstimate; }
}
