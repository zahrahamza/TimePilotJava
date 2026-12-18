package timepilot.exception;

public class TimePilotException extends Exception {
    private final String code;

    public TimePilotException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}