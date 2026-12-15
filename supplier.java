package model;

public class supplier extends baseentity {
    private String country;
    private boolean active;
    private int reliabilityScore;
    private int incidentCount;

    public supplier(String id, String name, String country, boolean active) {
        this(id, name, country, active, 95);
    }

    public supplier(String id, String name, String country, boolean active, int reliabilityScore) {
        super(id, name);
        this.country = country;
        this.active = active;
        this.reliabilityScore = Math.max(0, Math.min(100, reliabilityScore));
        this.incidentCount = 0;
    }

    public void recordDisruptionIncident(int delayDays) {
        this.incidentCount++;
        int penalty = Math.min(25, delayDays * 3);
        this.reliabilityScore = Math.max(10, this.reliabilityScore - penalty);
    }

    public String getcountry() {
        return country;
    }

    public boolean isactive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getReliabilityScore() {
        return reliabilityScore;
    }

    public int getIncidentCount() {
        return incidentCount;
    }

    @Override
    public String getSummary() {
        return country + " | active: " + (active ? "yes" : "no")
                + " | reliability: " + reliabilityScore + "% (incidents: " + incidentCount + ")";
    }
}
