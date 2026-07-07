package com.example.dailyroutelogger.data;

public class Session {
    private long id;
    private long startTime;
    private long endTime;
    private double totalDistance; // meters
    private int pointCount;

    public Session() {}

    public Session(long id, long startTime, long endTime, double totalDistance, int pointCount) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalDistance = totalDistance;
        this.pointCount = pointCount;
    }

    // Getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }
    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }
    public double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(double totalDistance) { this.totalDistance = totalDistance; }
    public int getPointCount() { return pointCount; }
    public void setPointCount(int pointCount) { this.pointCount = pointCount; }
}