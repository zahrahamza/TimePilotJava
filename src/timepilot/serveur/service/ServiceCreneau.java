package timepilot.serveur.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import timepilot.exception.CreneauIndisponibleException;
import timepilot.exception.ValidationException;
import timepilot.model.Creneau;
import timepilot.model.CreneauAlternatif;
import timepilot.persistence.DepotCreneau;

public class ServiceCreneau {

    private final DepotCreneau depotCreneaux;

    public ServiceCreneau(DepotCreneau depotCreneaux) {
        this.depotCreneaux = depotCreneaux;
    }

    public Creneau creer(long id, long utilisateurId, long tacheId,
                         LocalDate date, LocalTime heureDebut, int dureeMin)
            throws ValidationException, CreneauIndisponibleException {

        Creneau nouveau = new Creneau(
                id,
                utilisateurId,
                tacheId,
                date,
                heureDebut,
                dureeMin
        );

        Optional<Creneau> chevauchement =
                depotCreneaux
                        .listerParPeriode(
                                utilisateurId,
                                date,
                                date)
                        .stream()
                        .filter(creneau -> creneau.chevauche(nouveau))
                        .findFirst();

        if (chevauchement.isPresent()) {
            throw new CreneauIndisponibleException(
                    "CHEVAUCHEMENT",
                    "Le créneau chevauche un autre créneau.",
                    List.of()
            );
        }

        depotCreneaux.enregistrer(nouveau);
        return nouveau;
    }

    public Optional<Creneau> trouverParId(long id) {
        return depotCreneaux.trouverParId(id);
    }

    public List<Creneau> listerTous() {
        return depotCreneaux.listerTous();
    }

    public List<Creneau> listerParPeriode(
            long utilisateurId,
            LocalDate debut,
            LocalDate fin) {
        return depotCreneaux.listerParPeriode(
                utilisateurId,
                debut,
                fin);
    }

    public List<Creneau> listerParTache(long tacheId) {
        return depotCreneaux.listerParTache(tacheId);
    }

    public Creneau modifier(long id, LocalDate date,
                            LocalTime heureDebut, int dureeMin,
                            LocalDateTime maintenant)
            throws ValidationException, CreneauIndisponibleException {

        Creneau ancien = depotCreneaux.trouverParId(id)
                .orElseThrow(() ->
                        new ValidationException(
                                "Créneau introuvable : " + id));

        if (!ancien.estModifiable(maintenant)) {
            throw new ValidationException(
                    "Le créneau ne peut plus être modifié.");
        }

        Creneau nouveau = new Creneau(
                ancien.getId(),
                ancien.getUtilisateurId(),
                ancien.getTacheId(),
                date,
                heureDebut,
                dureeMin
        );

        Optional<Creneau> chevauchement =
                depotCreneaux
                        .listerParPeriode(
                                ancien.getUtilisateurId(),
                                date,
                                date)
                        .stream()
                        .filter(creneau -> creneau.getId() != id)
                        .filter(creneau -> creneau.chevauche(nouveau))
                        .findFirst();

        if (chevauchement.isPresent()) {
            throw new CreneauIndisponibleException(
                    "CHEVAUCHEMENT",
                    "Le créneau modifié chevauche un autre créneau.",
                    List.<CreneauAlternatif>of()
            );
        }

        depotCreneaux.enregistrer(nouveau);
        return nouveau;
    }

    public void supprimerParTache(long tacheId) {
        depotCreneaux.supprimerParTache(tacheId);
    }
}
