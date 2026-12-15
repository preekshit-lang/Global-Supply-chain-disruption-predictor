package util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class supplychainexception extends Exception {
    private final String errorCode;
    private final String timestamp;

    public supplychainexception(String message) {
        this("VALIDATION_ERROR", message);
    }

    public supplychainexception(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode == null ? "APP_ERROR" : errorCode;
        this.timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getFormattedAlert() {
        return "[" + timestamp + "] [" + errorCode + "] " + getMessage();
    }
}
