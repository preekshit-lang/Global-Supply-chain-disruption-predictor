package model;

public class mitigationaction extends baseentity {
    private String eventId;
    private String shipmentId;
    private String recommendedStep;
    private double estimatedSavings;
    private boolean executed;

    public mitigationaction(String id, String eventId, String shipmentId, String recommendedStep, double estimatedSavings) {
        super(id, "MIT-" + shipmentId);
        this.eventId = eventId;
        this.shipmentId = shipmentId;
        this.recommendedStep = recommendedStep;
        this.estimatedSavings = estimatedSavings;
        this.executed = false;
    }

    public void markExecuted() {
        this.executed = true;
    }

    public String getEventId() { return eventId; }
    public String getShipmentId() { return shipmentId; }
    public String getRecommendedStep() { return recommendedStep; }
    public double getEstimatedSavings() { return estimatedSavings; }
    public boolean isExecuted() { return executed; }

    @Override
    public String getSummary() {
        String state = executed ? "DONE" : "PENDING";
        return shipmentId + " [" + state + "] " + recommendedStep + " (save rs. " + String.format("%.0f", estimatedSavings) + ")";
    }
}
