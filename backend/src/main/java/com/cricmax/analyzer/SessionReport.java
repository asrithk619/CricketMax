package com.cricmax.analyzer;

import java.time.Instant;
import java.util.UUID;

public class SessionReport {
    private UUID id;
    private String playerName;
    private double swingPlane;
    private double backliftAngle;
    private double headStability;
    private Instant createdAt;

    public SessionReport() {
    }

    public SessionReport(UUID id, String playerName, double swingPlane, double backliftAngle, double headStability, Instant createdAt) {
        this.id = id;
        this.playerName = playerName;
        this.swingPlane = swingPlane;
        this.backliftAngle = backliftAngle;
        this.headStability = headStability;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public double getSwingPlane() {
        return swingPlane;
    }

    public void setSwingPlane(double swingPlane) {
        this.swingPlane = swingPlane;
    }

    public double getBackliftAngle() {
        return backliftAngle;
    }

    public void setBackliftAngle(double backliftAngle) {
        this.backliftAngle = backliftAngle;
    }

    public double getHeadStability() {
        return headStability;
    }

    public void setHeadStability(double headStability) {
        this.headStability = headStability;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
