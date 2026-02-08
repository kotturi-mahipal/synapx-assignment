package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssetDetails {

    private String assetType;
    private String assetId;
    private String estimatedDamage;

    public AssetDetails() {}

    public AssetDetails(String assetType, String assetId, String estimatedDamage) {
        this.assetType = assetType;
        this.assetId = assetId;
        this.estimatedDamage = estimatedDamage;
    }

    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }

    public String getAssetId() { return assetId; }
    public void setAssetId(String assetId) { this.assetId = assetId; }

    public String getEstimatedDamage() { return estimatedDamage; }
    public void setEstimatedDamage(String estimatedDamage) { this.estimatedDamage = estimatedDamage; }
}
