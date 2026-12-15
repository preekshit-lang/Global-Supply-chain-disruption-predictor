package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.shipment;
import model.shipmentcheckpoint;
import util.supplychainexception;

public class shipmenttracker {
    private final ArrayList<shipment> shipments = new ArrayList<>();
    private final ArrayList<shipmentcheckpoint> checkpoints = new ArrayList<>();

    public synchronized void add(shipment s, supplierdirectory directory) throws supplychainexception {
        if (s.getquantity() <= 0) {
            throw new supplychainexception("Shipment quantity must be greater than 0.");
        }
        if (find(s.getid()) != null) {
            throw new supplychainexception("Duplicate shipment ID already exists: " + s.getid());
        }
        directory.validateActiveSupplier(s.getsupplierid());
        shipments.add(s);
        recordCheckpoint(s.getid(), "Start Hub", "Added on route " + s.getrouteid());
    }

    public synchronized void loadExisting(List<shipment> saved) {
        shipments.clear();
        if (saved != null) {
            for (shipment s : saved) {
                shipments.add(s);
                recordCheckpoint(s.getid(), "Saved File", "Loaded status: " + s.getstatus());
            }
        }
    }

    public synchronized void recordCheckpoint(String shipmentId, String location, String note) {
        String cpId = "cp-" + (checkpoints.size() + 101);
        checkpoints.add(new shipmentcheckpoint(cpId, shipmentId, location, note));
    }

    public synchronized ArrayList<shipmentcheckpoint> getCheckpointsFor(String shipmentId) {
        ArrayList<shipmentcheckpoint> result = new ArrayList<>();
        for (shipmentcheckpoint cp : checkpoints) {
            if (cp.getShipmentId().equalsIgnoreCase(shipmentId)) {
                result.add(cp);
            }
        }
        return result;
    }

    public synchronized shipment find(String id) {
        if (id == null) return null;
        for (shipment s : shipments) {
            if (s.getid().equalsIgnoreCase(id.trim())) {
                return s;
            }
        }
        return null;
    }

    public synchronized ArrayList<shipment> getall() {
        return new ArrayList<>(shipments);
    }

    public synchronized ArrayList<shipment> getDelayedShipments() {
        ArrayList<shipment> delayed = new ArrayList<>();
        for (shipment s : shipments) {
            if (s.getstatus().equalsIgnoreCase(shipment.delayed) || s.getdelaydays() > 0) {
                delayed.add(s);
            }
        }
        return delayed;
    }

    public synchronized ArrayList<shipment> getSortedByDelay() {
        ArrayList<shipment> copy = new ArrayList<>(shipments);
        Collections.sort(copy, new shipmentdelaysorter());
        return copy;
    }
}
