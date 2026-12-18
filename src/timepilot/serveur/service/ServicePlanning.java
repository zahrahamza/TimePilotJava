package timepilot.serveur.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import timepilot.model.Creneau;
import timepilot.model.Planning;
import timepilot.persistence.DepotCreneau;

public class ServicePlanning {

    private final DepotCreneau depotCreneaux;

    public ServicePlanning(DepotCreneau depotCreneaux) {
        this.depotCreneaux = depotCreneaux;
    }

    public Planning creerPlanning(LocalDate debut, LocalDate fin) {
        Planning planning = new Planning(debut, fin);

        depotCreneaux
                .listerTous()
                .stream()
                .filter(creneau ->
                        !creneau.getDate().isBefore(debut))
                .filter(creneau ->
                        !creneau.getDate().isAfter(fin))
                .forEach(planning::ajouterCreneau);

        return planning;
    }

    public Planning creerPlanning(
            long utilisateurId,
            LocalDate debut,
            LocalDate fin) {

        Planning planning = new Planning(debut, fin);

        depotCreneaux
                .listerParPeriode(
                        utilisateurId,
                        debut,
                        fin)
                .forEach(planning::ajouterCreneau);

        return planning;
    }

    public Optional<Creneau> trouverChevauchement(
            Planning planning,
            Creneau nouveau) {
        return planning.trouverChevauchement(nouveau);
    }

    public List<Creneau> listerCreneaux(
            Planning planning,
            LocalDate date) {
        return planning.getCreneaux()
                .getOrDefault(date, List.of());
    }
}
