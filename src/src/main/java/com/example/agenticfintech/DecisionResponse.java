package com.example.agenticfintech;

public class DecisionResponse {
    private String decision;
    private String justification;
    private long latencyMs;

    public DecisionResponse(String decision, String justification) {
        this.decision = decision;
        this.justification = justification;
    }

    public String decision() { return decision; }
    public String justification() { return justification; }
    public long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
}
