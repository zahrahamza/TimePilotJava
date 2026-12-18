package timepilot.model;

import java.time.LocalDateTime;

public class Notification {

    private final long id;
    private final long utilisateurId;
    private final TypeNotification type;
    private final String titre;
    private final String message;
    private final LocalDateTime dateEnvoi;

    public Notification(
            long id,
            long utilisateurId,
            TypeNotification type,
            String titre,
            String message,
            LocalDateTime dateEnvoi) {
        this.id = id;
        this.utilisateurId = utilisateurId;
        this.type = type;
        this.titre = titre;
        this.message = message;
        this.dateEnvoi = dateEnvoi;
    }
    
    public long getId() {
        return id;
    }

    public long getUtilisateurId() {
        return utilisateurId;
    }

    public TypeNotification getType() {
        return type;
    }

    public String getTitre() {
        return titre;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

}
