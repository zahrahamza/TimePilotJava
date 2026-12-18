package timepilot.serveur.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import timepilot.exception.ValidationException;
import timepilot.model.Categorie;
import timepilot.model.Creneau;
import timepilot.model.Dependance;
import timepilot.model.Disponibilite;
import timepilot.model.Sauvegarde;
import timepilot.model.Tache;
import timepilot.persistence.DonneesSauvegarde;
import timepilot.persistence.GestionnaireSauvegardes;

public class ServiceSauvegarde {

    private final GestionnaireSauvegardes gestionnaire;

    public ServiceSauvegarde(
            GestionnaireSauvegardes gestionnaire) {

        if (gestionnaire == null) {
            throw new IllegalArgumentException(
                    "Le gestionnaire de sauvegardes est obligatoire.");
        }

        this.gestionnaire = gestionnaire;
    }

    public Sauvegarde creer(
            String identifiant,
            DonneesSauvegarde donnees)
            throws IOException, ValidationException {

        if (donnees == null) {
            throw new ValidationException(
                    "Aucune donnée à sauvegarder.");
        }

        validerDonnees(donnees, -1);

        return gestionnaire.creer(identifiant, donnees);
    }

    public List<Sauvegarde> lister(String identifiant)
            throws IOException {

        return gestionnaire.lister(identifiant);
    }

    public DonneesSauvegarde restaurer(
            String identifiant,
            Sauvegarde sauvegarde)
            throws IOException, ClassNotFoundException,
                   ValidationException {

        if (sauvegarde == null) {
            throw new ValidationException(
                    "Aucune sauvegarde sélectionnée.");
        }

        DonneesSauvegarde donnees =
                gestionnaire.lire(identifiant, sauvegarde);

        validerDonnees(donnees, -1);

        return donnees;
    }

    private void validerDonnees(
            DonneesSauvegarde donnees,
            long utilisateurId)
            throws ValidationException {

        Map<Long, Categorie> categories = new HashMap<>();
        Map<Long, Tache> taches = new HashMap<>();

        Set<Long> idsCategories = new HashSet<>();
        Set<Long> idsTaches = new HashSet<>();
        Set<Long> idsCreneaux = new HashSet<>();
        Set<Long> idsHoraires = new HashSet<>();

        for (Categorie c : donnees.getCategories()) {
            if (c == null) {
                throw new ValidationException(
                        "Une catégorie est invalide.");
            }

            if (!idsCategories.add(c.getId())) {
                throw new ValidationException(
                        "Identifiant de catégorie dupliqué.");
            }

            if (utilisateurId != -1
                    && c.getUtilisateurId() != utilisateurId) {
                throw new ValidationException(
                        "Une catégorie appartient à un autre utilisateur.");
            }

            c.valider();
            categories.put(c.getId(), c);
        }

        for (Tache t : donnees.getTaches()) {
            if (t == null) {
                throw new ValidationException(
                        "Une tâche est invalide.");
            }

            if (!idsTaches.add(t.getId())) {
                throw new ValidationException(
                        "Identifiant de tâche dupliqué.");
            }

            if (utilisateurId != -1
                    && t.getUtilisateurId() != utilisateurId) {
                throw new ValidationException(
                        "Une tâche appartient à un autre utilisateur.");
            }

            t.valider();

            if (!categories.containsKey(t.getCategorieId())) {
                throw new ValidationException(
                        "La catégorie de la tâche "
                                + t.getTitre() + " est introuvable.");
            }

            taches.put(t.getId(), t);
        }

        Map<Long, Set<Long>> graphe = new HashMap<>();

        for (Dependance d : donnees.getDependances()) {
            if (d == null) {
                throw new ValidationException(
                        "Une dépendance est invalide.");
            }

            if (d.tacheId() == d.prerequisId()) {
                throw new ValidationException(
                        "Une tâche ne peut pas dépendre d'elle-même.");
            }

            if (!taches.containsKey(d.tacheId())
                    || !taches.containsKey(d.prerequisId())) {
                throw new ValidationException(
                        "Une dépendance référence une tâche inexistante.");
            }

            Set<Long> prerequis = graphe.get(d.tacheId());

            if (prerequis == null) {
                prerequis = new HashSet<>();
                graphe.put(d.tacheId(), prerequis);
            }

            if (!prerequis.add(d.prerequisId())) {
                throw new ValidationException(
                        "Une dépendance est présente plusieurs fois.");
            }
        }

        verifierAbsenceCycle(graphe);

        for (Disponibilite h : donnees.getHoraires()) {
            if (h == null) {
                throw new ValidationException(
                        "Un horaire est invalide.");
            }

            if (!idsHoraires.add(h.getId())) {
                throw new ValidationException(
                        "Identifiant d'horaire dupliqué.");
            }

            if (utilisateurId != -1
                    && h.getUtilisateurId() != utilisateurId) {
                throw new ValidationException(
                        "Un horaire appartient à un autre utilisateur.");
            }

            h.valider();
        }

        List<Creneau> creneaux = donnees.getCreneaux();

        for (int i = 0; i < creneaux.size(); i++) {
            Creneau c = creneaux.get(i);

            if (c == null) {
                throw new ValidationException(
                        "Un créneau est invalide.");
            }

            if (!idsCreneaux.add(c.getId())) {
                throw new ValidationException(
                        "Identifiant de créneau dupliqué.");
            }

            if (utilisateurId != -1
                    && c.getUtilisateurId() != utilisateurId) {
                throw new ValidationException(
                        "Un créneau appartient à un autre utilisateur.");
            }

            c.valider();

            if (!taches.containsKey(c.getTacheId())) {
                throw new ValidationException(
                        "Le créneau référence une tâche inexistante.");
            }

            if (taches.get(c.getTacheId()).getUtilisateurId()
                    != c.getUtilisateurId()) {
                throw new ValidationException(
                        "Le créneau et sa tâche n'appartiennent pas "
                                + "au même utilisateur.");
            }

            for (int j = i + 1; j < creneaux.size(); j++) {
                Creneau autre = creneaux.get(j);

                if (c.getUtilisateurId() == autre.getUtilisateurId()
                        && c.chevauche(autre)) {
                    throw new ValidationException(
                            "Deux créneaux se chevauchent : "
                                    + c.getId() + " et " + autre.getId());
                }
            }
        }
    }

    private void verifierAbsenceCycle(
            Map<Long, Set<Long>> graphe)
            throws ValidationException {

        Set<Long> visites = new HashSet<>();
        Set<Long> enCours = new HashSet<>();

        for (Long id : graphe.keySet()) {
            if (contientCycle(id, graphe, visites, enCours)) {
                throw new ValidationException(
                        "La sauvegarde contient un cycle de dépendances.");
            }
        }
    }

    private boolean contientCycle(
            Long id,
            Map<Long, Set<Long>> graphe,
            Set<Long> visites,
            Set<Long> enCours) {

        if (enCours.contains(id)) {
            return true;
        }

        if (visites.contains(id)) {
            return false;
        }

        visites.add(id);
        enCours.add(id);

        Set<Long> prerequis = graphe.get(id);

        if (prerequis != null) {
            for (Long prerequisId : prerequis) {
                if (contientCycle(
                        prerequisId,
                        graphe,
                        visites,
                        enCours)) {
                    return true;
                }
            }
        }

        enCours.remove(id);
        return false;
    }
}
