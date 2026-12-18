package timepilot.model;
import java.io.Serializable;
import timepilot.exception.ValidationException;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class Disponibilite implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long utilisateurId;
    private DayOfWeek jourSemaine;
    private LocalTime heureDebut;
    private LocalTime heureFin;

    public Disponibilite(long id, long utilisateurId,
                         DayOfWeek jourSemaine,
                         LocalTime heureDebut,
                         LocalTime heureFin)
            throws ValidationException {

        this.id = id;
        this.utilisateurId = utilisateurId;
        this.jourSemaine = jourSemaine;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;

        valider();
    }

    public void valider() throws ValidationException {

        if (jourSemaine == null
                || heureDebut == null
                || heureFin == null) {
            throw new ValidationException(
                    "Les informations de disponibilité sont obligatoires.");
        }

        if (!heureDebut.isBefore(heureFin)) {
            throw new ValidationException(
                    "L'heure de début doit précéder l'heure de fin.");
        }

        if (heureDebut.getMinute() % 15 != 0
                || heureFin.getMinute() % 15 != 0) {
            throw new ValidationException(
                    "Les horaires doivent être des multiples de 15 minutes.");
        }
    }

    public long getId() {
        return id;
    }

    public long getUtilisateurId() {
        return utilisateurId;
    }

    public DayOfWeek getJourSemaine() {
        return jourSemaine;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public int dureeMin() {
        if (heureDebut == null || heureFin == null) {
            return 0;
        }

        return (heureFin.toSecondOfDay()
                - heureDebut.toSecondOfDay()) / 60;
    }

    public int getDureeMin() {
        return dureeMin();
    }
}