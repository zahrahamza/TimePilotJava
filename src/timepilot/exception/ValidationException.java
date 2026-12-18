package timepilot.exception;

public class ValidationException extends TimePilotException {

    public ValidationException(String message) {
        super("VALIDATION", message);
    }

    public ValidationException(String champ, String message) {
        super("VALIDATION", "[" + champ + "] " + message);
    }
}