package timepilot.serveur.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import timepilot.exception.DependanceCirculaireException;
import timepilot.exception.TransitionInterditeException;
import timepilot.exception.ValidationException;
import timepilot.model.Statut;
import timepilot.model.Tache;
import timepilot.persistence.DepotTache;
import timepilot.planning.GrapheDependances;

public class ServiceTache {

    private final DepotTache depotTaches;
    private final GrapheDependances graphe;

    public ServiceTache(
            DepotTache depotTaches,
            GrapheDependances graphe) {
        this.depotTaches = depotTaches;
        this.graphe = graphe;
    }

    public Tache creer(
            long id,
            long utilisateurId,
            long categorieId,
            String titre,
            String description,
            LocalDate dateLimite)
            throws ValidationException {

        Tache tache = new Tache(
                id,
                utilisateurId,
                categorieId,
                titre,
                description,
                dateLimite
        );

        depotTaches.enregistrer(tache);
        return tache;
    }

    public Optional<Tache> trouverParId(long id) {
        return depotTaches.trouverParId(id);
    }

    public List<Tache> listerToutes() {
        return depotTaches.listerTous();
    }

    public List<Tache> listerParUtilisateur(long utilisateurId) {
        return depotTaches.listerParUtilisateur(utilisateurId);
    }

    public Tache modifierTitre(
            long id,
            String nouveauTitre)
            throws ValidationException {

        Tache tache = depotTaches.trouverParId(id)
                .orElseThrow(() ->
                        new ValidationException(
                                "Tâche introuvable : " + id));

        tache.setTitre(nouveauTitre);
        depotTaches.enregistrer(tache);
        return tache;
    }

    public Tache modifierDateLimite(
            long id,
            LocalDate nouvelleDateLimite)
            throws ValidationException {

        Tache tache = depotTaches.trouverParId(id)
                .orElseThrow(() ->
                        new ValidationException(
                                "Tâche introuvable : " + id));

        tache.setDateLimite(nouvelleDateLimite);
        depotTaches.enregistrer(tache);
        return tache;
    }

    public Tache changerEtat(
            long id,
            Statut nouvelEtat,
            LocalDateTime maintenant)
            throws TransitionInterditeException,
                   ValidationException {

        Tache tache = depotTaches.trouverParId(id)
                .orElseThrow(() ->
                        new ValidationException(
                                "Tâche introuvable : " + id));

        boolean prerequisTermines =
                graphe.verifierPrerequis(
                        id,
                        prerequisId ->
                                depotTaches
                                        .trouverParId(prerequisId)
                                        .map(prerequis ->
                                                prerequis.getEtat()
                                                        == Statut.TERMINEE)
                                        .orElse(false)
                );

        tache.changerEtat(
                nouvelEtat,
                prerequisTermines,
                maintenant
        );

        tache.incrementerVersion();
        depotTaches.enregistrer(tache);
        return tache;
    }

    public void ajouterDependance(
            long tacheId,
            long prerequisId)
            throws DependanceCirculaireException,
                   ValidationException {

        if (depotTaches.trouverParId(tacheId).isEmpty()
                || depotTaches.trouverParId(prerequisId).isEmpty()) {
            throw new ValidationException(
                    "La tâche ou son prérequis est introuvable.");
        }

        graphe.ajouter(tacheId, prerequisId);
    }

    public void supprimer(long id) {
        depotTaches.supprimer(id);
    }
}
