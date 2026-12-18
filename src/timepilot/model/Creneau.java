package timepilot.model;

import java.io.Serializable;

import timepilot.exception.ValidationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Creneau implements Serializable {
    private static final long serialVersionUID = 1L;


    private long id;
    private long utilisateurId;
    private long tacheId;
    private LocalDate date;
    private LocalTime heureDebut;
    private int dureeMin;

    public Creneau(long id, long utilisateurId, long tacheId, LocalDate date, LocalTime heureDebut, int dureeMin) throws ValidationException {
        this.id = id;
        this.utilisateurId = utilisateurId;
        this.tacheId = tacheId;
        this.date = date;
        this.heureDebut = heureDebut;
        this.dureeMin = dureeMin;
        valider();
    }

    /**
     * RG-10 : Multiples de 15 minutes, fin max 24:00 (début de jour suivant).
     */
    public void valider() throws ValidationException {
        if (dureeMin < 15 || dureeMin % 15 != 0) {
            throw new ValidationException("La durée doit être un multiple de 15 min (minimum 15 min).");
        }
        if (heureDebut.getMinute() % 15 != 0) {
            throw new ValidationException("L'heure de début doit être un multiple de 15 minutes.");
        }
        long minutesTotales = heureDebut.toSecondOfDay() / 60 + dureeMin;
        if (minutesTotales > 24 * 60) {
            throw new ValidationException("Le créneau ne peut pas dépasser 24:00 de la même journée.");
        }
    }

    public LocalDateTime debut() {
        return LocalDateTime.of(date, heureDebut);
    }

    public LocalDateTime fin() {
        return debut().plusMinutes(dureeMin);
    }

    /**
     * RG-11 : Deux créneaux ne se chevauchent pas (se toucher fin == debut est autorisé).
     */
    public boolean chevauche(Creneau autre) {
        if (!this.date.equals(autre.date)) return false;
        return this.debut().isBefore(autre.fin()) && autre.debut().isBefore(this.fin());
    }

    // RG-13 : Modifiable uniquement si début est strictement postérieur à maintenant
    public boolean estModifiable(LocalDateTime maintenant) {
        return debut().isAfter(maintenant);
    }

    public long getId() { return id; }
    public long getUtilisateurId() { return utilisateurId; }
    public long getTacheId() { return tacheId; }
    public LocalDate getDate() { return date; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public int getDureeMin() { return dureeMin; }
}