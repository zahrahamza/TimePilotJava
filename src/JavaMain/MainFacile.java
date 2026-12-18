package JavaMain;

import java.nio.file.Files;
import java.nio.file.Path;
import timepilot.model.Sauvegarde;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import timepilot.exception.DependanceCirculaireException;
import timepilot.exception.TransitionInterditeException;
import timepilot.exception.ValidationException;
import timepilot.model.Categorie;
import timepilot.model.Creneau;
import timepilot.model.Dependance;
import timepilot.model.Disponibilite;
import timepilot.model.Planning;
import timepilot.model.Statut;
import timepilot.model.Tache;
import timepilot.model.Utilisateur;
import timepilot.persistence.DepotCreneau;
import timepilot.persistence.DepotCreneauMemoire;
import timepilot.persistence.DepotTache;
import timepilot.persistence.DepotTacheMemoire;
import timepilot.persistence.DonneesSauvegarde;
import timepilot.persistence.GestionnaireSauvegardes;
import timepilot.planning.GrapheDependances;
import timepilot.serveur.service.ServiceSauvegarde;

public class MainFacile {

    private static final long UTILISATEUR_ID = 1;
    private static final String HASH_DEMO = "hash-demo-a-remplacer";

    public static void main(String[] args) {
        afficherTitre("DEMONSTRATION TIMEPILOT");

        try {
            afficherTitre("1. UTILISATEUR");

            Utilisateur utilisateur = new Utilisateur(
                    UTILISATEUR_ID,
                    "Alex",
                    "alex@example.com",
                    HASH_DEMO
            );

            afficherAjout("Utilisateur",
                    utilisateur.getNom() + " / "
                            + utilisateur.getEmail());

            afficherTitre("2. CATEGORIE");

            Categorie categorie = new Categorie(
                    1,
                    utilisateur.getId(),
                    "Études",
                    null,
                    false
            );

            afficherAjout("Categorie", categorie.getNom());

            afficherTitre("3. TACHES");

            LocalDate aujourdHui = LocalDate.now();

            Tache revision = new Tache(
                    1,
                    utilisateur.getId(),
                    categorie.getId(),
                    "Réviser Java",
                    "Revoir les classes, les objets et les exceptions.",
                    aujourdHui.plusDays(5)
            );

            Tache exercices = new Tache(
                    2,
                    utilisateur.getId(),
                    categorie.getId(),
                    "Faire les exercices",
                    "Faire les exercices après la révision.",
                    aujourdHui.plusDays(7)
            );

            afficherAjout("Tâche", revision.getTitre());
            afficherAjout("Tâche", exercices.getTitre());

            afficherTitre("4. DEPENDANCE");

            GrapheDependances graphe = new GrapheDependances();
            graphe.ajouter(exercices.getId(), revision.getId());

            afficherAjout("Dépendance",
                    "« " + exercices.getTitre()
                            + " » dépend de « "
                            + revision.getTitre() + " »");

            afficherTitre("5. DISPONIBILITE");

            Disponibilite disponibilite = new Disponibilite(
                    1,
                    utilisateur.getId(),
                    DayOfWeek.MONDAY,
                    LocalTime.of(8, 0),
                    LocalTime.of(18, 0)
            );

            afficherAjout("Disponibilité",
                    disponibilite.getJourSemaine()
                            + " de " + disponibilite.getHeureDebut()
                            + " à " + disponibilite.getHeureFin());

            afficherTitre("6. CRENEAUX");

            LocalDate dateCreneau =
                    prochainJour(DayOfWeek.MONDAY);

            Creneau creneauRevision = new Creneau(
                    1,
                    utilisateur.getId(),
                    revision.getId(),
                    dateCreneau,
                    LocalTime.of(9, 0),
                    60
            );

            Creneau creneauExercices = new Creneau(
                    2,
                    utilisateur.getId(),
                    exercices.getId(),
                    dateCreneau,
                    LocalTime.of(10, 0),
                    45
            );

            afficherAjout("Créneau",
                    creneauRevision.getDate()
                            + ", de " + creneauRevision.debut().toLocalTime()
                            + " à " + creneauRevision.fin().toLocalTime()
                            + " (" + creneauRevision.getDureeMin() + " min)");

            afficherAjout("Créneau",
                    creneauExercices.getDate()
                            + ", de " + creneauExercices.debut().toLocalTime()
                            + " à " + creneauExercices.fin().toLocalTime()
                            + " (" + creneauExercices.getDureeMin() + " min)");


            afficherTitre("7. LOGIQUE INTERNE");

            System.out.println("[INTERNE] Utilisateur id = "
                    + utilisateur.getId());

            System.out.println("[INTERNE] Catégorie "
                    + categorie.getId()
                    + " -> utilisateur "
                    + categorie.getUtilisateurId());

            System.out.println("[INTERNE] Tâche "
                    + revision.getId()
                    + " -> catégorie "
                    + revision.getCategorieId()
                    + " -> utilisateur "
                    + revision.getUtilisateurId());

            System.out.println("[INTERNE] Prérequis de "
                    + exercices.getTitre() + " : "
                    + graphe.getPrerequis(exercices.getId()));

            System.out.println("[INTERNE] États initiaux : "
                    + revision.getEtat() + " / "
                    + exercices.getEtat());

            System.out.println("[INTERNE] Urgence révision = "
                    + revision.calculerUrgence(aujourdHui, null));

            System.out.println("[INTERNE] Retard révision = "
                    + revision.estEnRetard(aujourdHui));

            System.out.println("[INTERNE] Durée disponible = "
                    + disponibilite.getDureeMin() + " minutes");

            System.out.println("[INTERNE] Chevauchement des créneaux = "
                    + creneauRevision.chevauche(creneauExercices));

            afficherTitre("8. PLANNING ET CHEVAUCHEMENT");

            Planning planning = new Planning(
                    dateCreneau,
                    dateCreneau
            );

            planning.ajouterCreneau(creneauRevision);
            planning.ajouterCreneau(creneauExercices);

            Creneau nouveauCreneau = new Creneau(
                    3,
                    utilisateur.getId(),
                    exercices.getId(),
                    dateCreneau,
                    LocalTime.of(9, 30),
                    30
            );

            var chevauchement =
                    planning.trouverChevauchement(nouveauCreneau);

            if (chevauchement.isPresent()) {
                System.out.println("[TEST] Chevauchement détecté avec "
                        + chevauchement.get().getId());
            } else {
                System.out.println("[TEST] Aucun chevauchement détecté");
            }

            afficherTitre("9. CAS D'ERREUR");

            testerCategorieVide(utilisateur);
            testerTacheSansTitre(utilisateur, categorie);
            testerCreneauTropCourt(utilisateur, revision);
            testerDependanceCirculaire(graphe,
                    revision,
                    exercices);
            testerEtatInterdit(exercices);

            afficherTitre("10. CHANGEMENTS D'ÉTAT");

            revision.changerEtat(
                    Statut.EN_COURS,
                    true,
                    LocalDateTime.now()
            );

            System.out.println("[INTERNE] Révision : "
                    + revision.getEtat());

            revision.changerEtat(
                    Statut.TERMINEE,
                    true,
                    LocalDateTime.now()
            );

            System.out.println("[INTERNE] Révision : "
                    + revision.getEtat());

            boolean prerequisTermines =
                    graphe.verifierPrerequis(
                            exercices.getId(),
                            id -> id == revision.getId()
                                    && revision.getEtat()
                                    == Statut.TERMINEE
                    );

            System.out.println("[INTERNE] Prérequis terminés = "
                    + prerequisTermines);

            exercices.changerEtat(
                    Statut.EN_COURS,
                    prerequisTermines,
                    LocalDateTime.now()
            );

            System.out.println("[INTERNE] Exercices : "
                    + exercices.getEtat());

            afficherTitre("11. DEPOTS EN MEMOIRE");

            DepotTache depotTaches = new DepotTacheMemoire();
            DepotCreneau depotCreneaux =
                    new DepotCreneauMemoire();

            depotTaches.enregistrer(revision);
            depotTaches.enregistrer(exercices);
            depotCreneaux.enregistrer(creneauRevision);
            depotCreneaux.enregistrer(creneauExercices);

            System.out.println("[MEMOIRE] Tâches = "
                    + depotTaches
                            .listerParUtilisateur(
                                    utilisateur.getId())
                            .size());

            System.out.println("[MEMOIRE] Créneaux = "
                    + depotCreneaux
                            .listerParPeriode(
                                    utilisateur.getId(),
                                    dateCreneau,
                                    dateCreneau)
                            .size());

            afficherTitre("12. STATISTIQUES");

            List<Tache> listeTaches = new ArrayList<>();
            listeTaches.add(revision);
            listeTaches.add(exercices);

            long terminées = listeTaches.stream()
                    .filter(t -> t.getEtat() == Statut.TERMINEE)
                    .count();

            System.out.println("[INTERNE] Nombre de tâches = "
                    + listeTaches.size());

            System.out.println("[INTERNE] Tâches terminées = "
                    + terminées);

            afficherTitre("13. SAUVEGARDE");

            Path dossier =
                    Files.createDirectories(
                            Path.of("dossier_sauvegarde")
                    );

            GestionnaireSauvegardes gestionnaire =
                    new GestionnaireSauvegardes(dossier);

            ServiceSauvegarde service =
                    new ServiceSauvegarde(gestionnaire);

            DonneesSauvegarde donnees =
                    new DonneesSauvegarde(
                            List.of(categorie),
                            listeTaches,
                            List.of(new Dependance(
                                    exercices.getId(),
                                    revision.getId()
                            )),
                            List.of(disponibilite),
                            List.of(creneauRevision,
                                    creneauExercices)
                    );

            Sauvegarde fichier = service.creer("demo", donnees);

            System.out.println("[SAUVEGARDE] Fichier : "
                    + fichier.getNomFichier());

            afficherTitre("14. RESTAURATION");

            DonneesSauvegarde restauration =
                    service.restaurer("demo", fichier);

            System.out.println("[RESTAURATION] Catégories = "
                    + restauration.getCategories().size());

            System.out.println("[RESTAURATION] Tâches = "
                    + restauration.getTaches().size());

            System.out.println("[RESTAURATION] Dépendances = "
                    + restauration.getDependances().size());

            System.out.println("[RESTAURATION] Disponibilités = "
                    + restauration.getHoraires().size());

            System.out.println("[RESTAURATION] Créneaux = "
                    + restauration.getCreneaux().size());

            afficherTitre("FIN");

            System.out.println("La démonstration s'est terminée.");
        } catch (Exception erreur) {
            System.out.println("[ERREUR INATTENDUE] "
                    + erreur.getMessage());
            erreur.printStackTrace();
        }
    }

    private static LocalDate prochainJour(DayOfWeek jour) {
        LocalDate date = LocalDate.now();

        while (date.getDayOfWeek() != jour) {
            date = date.plusDays(1);
        }

        return date;
    }

    private static void testerCategorieVide(
            Utilisateur utilisateur) {

        try {
            new Categorie(
                    999,
                    utilisateur.getId(),
                    " ",
                    "#FFFFFF",
                    false
            );

            System.out.println("[ERREUR ABSENTE]"
                    + " Catégorie vide acceptée.");
        } catch (ValidationException erreur) {
            System.out.println("[ERREUR ATTENDUE] "
                    + erreur.getMessage());
        }
    }

    private static void testerTacheSansTitre(
            Utilisateur utilisateur,
            Categorie categorie) {

        try {
            new Tache(
                    999,
                    utilisateur.getId(),
                    categorie.getId(),
                    " ",
                    "Titre manquant",
                    LocalDate.now().plusDays(1)
            );

            System.out.println("[ERREUR ABSENTE]"
                    + " Tâche sans titre acceptée.");
        } catch (ValidationException erreur) {
            System.out.println("[ERREUR ATTENDUE] "
                    + erreur.getMessage());
        }
    }

    private static void testerCreneauTropCourt(
            Utilisateur utilisateur,
            Tache tache) {

        try {
            new Creneau(
                    999,
                    utilisateur.getId(),
                    tache.getId(),
                    LocalDate.now().plusDays(1),
                    LocalTime.of(14, 0),
                    20
            );

            System.out.println("[ERREUR ABSENTE]"
                    + " Créneau trop court accepté.");
        } catch (ValidationException erreur) {
            System.out.println("[ERREUR ATTENDUE] "
                    + erreur.getMessage());
        }
    }

    private static void testerDependanceCirculaire(
            GrapheDependances graphe,
            Tache revision,
            Tache exercices) {

        try {
            graphe.ajouter(
                    revision.getId(),
                    exercices.getId()
            );

            System.out.println("[ERREUR ABSENTE]"
                    + " Dépendance circulaire acceptée.");
        } catch (DependanceCirculaireException erreur) {
            System.out.println("[ERREUR ATTENDUE] "
                    + erreur.getMessage());
        }
    }

    private static void testerEtatInterdit(Tache exercices) {
        try {
            exercices.changerEtat(
                    Statut.EN_COURS,
                    false,
                    LocalDateTime.now()
            );

            System.out.println("[ERREUR ABSENTE]"
                    + " Transition interdite acceptée.");
        } catch (TransitionInterditeException erreur) {
            System.out.println("[ERREUR ATTENDUE] "
                    + erreur.getMessage());
        }
    }

    private static void afficherTitre(String titre) {
        System.out.println();
        System.out.println("---------------------------------");
        System.out.println(titre);
        System.out.println("---------------------------------");
    }

    private static void afficherAjout(
            String type,
            String detail) {

        System.out.println("[AJOUT] " + type
                + " : " + detail);
    }
}
