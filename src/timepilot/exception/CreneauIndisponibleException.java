
package timepilot.exception;

import timepilot.model.CreneauAlternatif;
import java.util.Collections;
import java.util.List;
public class CreneauIndisponibleException extends TimePilotException {
    private final List<CreneauAlternatif> alternatives;

    public CreneauIndisponibleException(String cause, String message, List<CreneauAlternatif> alternatives) {
        super("CRENEAU", message);
        this.alternatives = alternatives != null ? alternatives : Collections.emptyList();
    }

    public List<CreneauAlternatif> getAlternatives() {
        return alternatives;
    }
}
