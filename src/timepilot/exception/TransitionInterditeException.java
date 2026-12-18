package timepilot.exception;


public class TransitionInterditeException extends TimePilotException {

    // Constructeur obligatoire qui transmet le code "TRANSITION" et le message
    public TransitionInterditeException(String message) {
        super("TRANSITION", message);
    }
}