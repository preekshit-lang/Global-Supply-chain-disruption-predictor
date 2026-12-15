package model;

public class shipmentcheckpoint extends baseentity {
    private String shipmentId;
    private String location;
    private String statusNote;

    public shipmentcheckpoint(String id, String shipmentId, String location, String statusNote) {
        super(id, "CP-" + shipmentId);
        this.shipmentId = shipmentId;
        this.location = location;
        this.statusNote = statusNote;
    }

    public String getShipmentId() { return shipmentId; }
    public String getLocation() { return location; }
    public String getStatusNote() { return statusNote; }

    @Override
    public String getSummary() {
        return createdAt + " | " + shipmentId + " @ " + location + " -> " + statusNote;
    }
}
