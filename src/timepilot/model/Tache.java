package timepilot.model;
import java.io.Serializable;
import timepilot.exception.TransitionInterditeException;
import timepilot.exception.ValidationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Tache implements Serializable {
    private static final long serialVersionUID = 1L;


    private long id;
    private long utilisateurId;
    private long categorieId;
    private String titre;
    private String description;
    private LocalDate dateLimite;
    private Statut etat;
    private int version;
    private LocalDateTime dateTerminaison;

    public Tache(long id, long utilisateurId, long categorieId,
                 String titre, String description, LocalDate dateLimite)
            throws ValidationException {

        this.id = id;
        this.utilisateurId = utilisateurId;
        this.categorieId = categorieId;
        this.titre = titre != null ? titre.trim() : "";
        this.description = description;
        this.dateLimite = dateLimite;
        this.etat = Statut.A_FAIRE;
        this.version = 1;
        this.dateTerminaison = null;

        valider();
    }

    public void valider() throws ValidationException {

        if (titre == null || titre.trim().isEmpty()
                || titre.length() > 100) {
            throw new ValidationException(
                    "Le titre doit contenir entre 1 et 100 caractères.");
        }

        if (dateLimite == null) {
            throw new ValidationException(
                    "La date limite est obligatoire.");
        }
    }

    public void changerEtat(Statut nouvelEtat,
                            boolean tousPrerequisTermines,
                            LocalDateTime maintenant)
            throws TransitionInterditeException {

        if (nouvelEtat == null || nouvelEtat == this.etat) {
            return;
        }

        if ((nouvelEtat == Statut.EN_COURS
                || nouvelEtat == Statut.TERMINEE)
                && !tousPrerequisTermines) {

            throw new TransitionInterditeException(
                    "Impossible de changer d'état : des prérequis ne sont pas terminés.");
        }

        boolean permise = switch (this.etat) {
            case A_FAIRE ->
                    nouvelEtat == Statut.EN_COURS
                            || nouvelEtat == Statut.TERMINEE;

            case EN_COURS ->
                    nouvelEtat == Statut.TERMINEE
                            || nouvelEtat == Statut.A_FAIRE;

            case TERMINEE ->
                    nouvelEtat == Statut.EN_COURS;
        };

        if (!permise) {
            throw new TransitionInterditeException(
                    "Transition interdite de " + this.etat
                            + " vers " + nouvelEtat);
        }

        this.etat = nouvelEtat;

        if (nouvelEtat == Statut.TERMINEE) {
            this.dateTerminaison = maintenant;
        } else {
            this.dateTerminaison = null;
        }
    }

    public boolean estEnRetard(LocalDate aujourdhui) {
        return this.etat != Statut.TERMINEE
                && this.dateLimite.isBefore(aujourdhui);
    }

    public Urgence calculerUrgence(LocalDate aujourdhui,
                                   LocalDate echeanceEffective) {

        LocalDate cible = echeanceEffective != null
                ? echeanceEffective : this.dateLimite;

        long jours = ChronoUnit.DAYS.between(aujourdhui, cible);

        if (jours <= 1) return Urgence.CRITIQUE;
        if (jours <= 3) return Urgence.ELEVEE;
        if (jours <= 7) return Urgence.NORMALE;

        return Urgence.FAIBLE;
    }

    /*
     * Cette méthode est utilisée uniquement lors de la restauration
     * d'une sauvegarde.
     */
    public void restaurerEtat(Statut etat,
                              int version,
                              LocalDateTime dateTerminaison)
            throws ValidationException {

        if (etat == null) {
            throw new ValidationException("Statut invalide.");
        }

        if (version < 1) {
            throw new ValidationException("Version de tâche invalide.");
        }

        if (etat == Statut.TERMINEE && dateTerminaison == null) {
            throw new ValidationException(
                    "Une tâche terminée doit avoir une date de terminaison.");
        }

        if (etat != Statut.TERMINEE && dateTerminaison != null) {
            throw new ValidationException(
                    "Une tâche non terminée ne doit pas avoir de date de terminaison.");
        }

        this.etat = etat;
        this.version = version;
        this.dateTerminaison = dateTerminaison;
    }

    public long getId() {
        return id;
    }

    public long getUtilisateurId() {
        return utilisateurId;
    }

    public long getCategorieId() {
        return categorieId;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDateLimite() {
        return dateLimite;
    }

    public Statut getEtat() {
        return etat;
    }

    public int getVersion() {
        return version;
    }

    public LocalDateTime getDateTerminaison() {
        return dateTerminaison;
    }

    public void incrementerVersion() {
        this.version++;
    }

    public void setTitre(String titre) throws ValidationException {
        this.titre = titre != null ? titre.trim() : "";
        valider();
    }

    public void setDateLimite(LocalDate dateLimite)
            throws ValidationException {

        this.dateLimite = dateLimite;
        valider();
    }
}