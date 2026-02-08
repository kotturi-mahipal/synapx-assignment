package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IncidentInfo {

    private String date;
    private String time;
    private String location;
    private String description;

    public IncidentInfo() {}

    public IncidentInfo(String date, String time, String location, String description) {
        this.date = date;
        this.time = time;
        this.location = location;
        this.description = description;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
