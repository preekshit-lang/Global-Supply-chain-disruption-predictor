package util;

import model.shipment;

public class inputvalidator {

    public static boolean isnumber(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = text.trim();
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static int parsePositiveInt(String text, String fieldName) throws supplychainexception {
        if (!isnumber(text)) {
            throw new supplychainexception(fieldName + " must be a positive whole number.");
        }
        int val = Integer.parseInt(text.trim());
        if (val <= 0) {
            throw new supplychainexception(fieldName + " must be greater than 0.");
        }
        return val;
    }

    public static double parsePositiveDouble(String text, String fieldName) throws supplychainexception {
        if (text == null || text.trim().isEmpty()) {
            throw new supplychainexception(fieldName + " cannot be empty.");
        }
        try {
            double val = Double.parseDouble(text.trim());
            if (val <= 0) {
                throw new supplychainexception(fieldName + " must be greater than 0.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new supplychainexception(fieldName + " must be a valid numeric amount.");
        }
    }

    public static String requireNonEmpty(String text, String fieldName) throws supplychainexception {
        if (text == null || text.trim().isEmpty()) {
            throw new supplychainexception(fieldName + " cannot be empty.");
        }
        return text.trim();
    }

    public static boolean isvalidstatus(String status) {
        if (status == null) return false;
        for (String valid : shipment.statuslist) {
            if (valid.equalsIgnoreCase(status.trim())) {
                return true;
            }
        }
        return false;
    }
}
