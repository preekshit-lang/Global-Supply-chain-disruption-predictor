package service;

import java.util.ArrayList;
import java.util.HashMap;
import model.supplier;
import model.suppliercontract;
import util.supplychainexception;

public class supplierdirectory {
    private final HashMap<String, supplier> suppliers = new HashMap<>();
    private final HashMap<String, suppliercontract> contractsBySupplier = new HashMap<>();

    public void add(supplier s) {
        if (s != null) {
            suppliers.put(s.getid().toLowerCase(), s);
        }
    }

    public void addContract(suppliercontract contract) {
        if (contract != null) {
            contractsBySupplier.put(contract.getSupplierId().toLowerCase(), contract);
        }
    }

    public supplier get(String id) {
        return id == null ? null : suppliers.get(id.toLowerCase());
    }

    public suppliercontract getContractForSupplier(String supplierId) {
        if (supplierId == null) return null;
        return contractsBySupplier.get(supplierId.toLowerCase());
    }

    public supplier validateActiveSupplier(String supplierId) throws supplychainexception {
        supplier s = get(supplierId);
        if (s == null) {
            throw new supplychainexception("Supplier ID not found: " + supplierId);
        }
        if (!s.isactive()) {
            throw new supplychainexception("Supplier is currently suspended/inactive: " + s.getname());
        }
        return s;
    }

    public void recordSupplierDisruption(String supplierId, int delayDays) {
        supplier s = get(supplierId);
        if (s != null) {
            s.recordDisruptionIncident(delayDays);
        }
    }

    public ArrayList<supplier> getAllSuppliers() {
        return new ArrayList<>(suppliers.values());
    }

    public ArrayList<suppliercontract> getAllContracts() {
        return new ArrayList<>(contractsBySupplier.values());
    }
}
