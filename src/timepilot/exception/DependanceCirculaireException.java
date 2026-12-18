package timepilot.exception;



public class DependanceCirculaireException extends TimePilotException {

    private static final long serialVersionUID = 1L;

    public DependanceCirculaireException(String cyclePath) {
        super("CYCLE", "Ajout impossible : cycle " + cyclePath);
    }
}
