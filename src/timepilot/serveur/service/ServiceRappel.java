package timepilot.serveur.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import timepilot.model.Alerte;
import timepilot.model.Creneau;
import timepilot.model.Notification;
import timepilot.model.Planning;
import timepilot.model.TypeAlerte;
import timepilot.model.TypeNotification;
import timepilot.persistence.DepotCreneau;
import timepilot.persistence.DepotTache;

public class ServiceRappel {

    private final DepotCreneau depotCreneaux;
   

    public ServiceRappel(
            DepotCreneau depotCreneaux,
            DepotTache depotTaches) {
        this.depotCreneaux = depotCreneaux;
       
    }

    public List<Alerte> genererAlertes(
            Planning planning,
            LocalDateTime maintenant) {

        List<Alerte> alertes = new ArrayList<>();

        planning.getCreneaux().values().forEach(creneaux ->
                creneaux.forEach(creneau ->
                        verifierCreneau(creneau, maintenant)
                                .ifPresent(alertes::add)));

        alertes.forEach(planning::ajouterAlerte);
        return alertes;
    }

    public java.util.Optional<Alerte> verifierCreneau(
            Creneau creneau,
            LocalDateTime maintenant) {

        if (maintenant.isBefore(creneau.debut())
                && maintenant.until(creneau.debut(), ChronoUnit.MINUTES) <= 30) {

        	return java.util.Optional.of(new Alerte(
        	        TypeAlerte.TACHE_NON_PLANIFIEE,
        	        creneau.getTacheId(),
        	        30,
        	        "Le créneau commence dans moins de 30 minutes."
        	));

        }

        if (!maintenant.isBefore(creneau.debut())
                && maintenant.isBefore(creneau.fin())) {

        	return java.util.Optional.of(new Alerte(
        	        TypeAlerte.TACHE_NON_PLANIFIEE,
        	        creneau.getTacheId(),
        	        0,
        	        "Le créneau est en cours."
        	));

        }

        return java.util.Optional.empty();
    }

    public Notification creerNotification(
            long id,
            long utilisateurId,
            String titre,
            String message,
            LocalDateTime dateEnvoi) {

        return new Notification(
				id,
				utilisateurId,
				TypeNotification.RAPPEL,
				titre,
				message,
				dateEnvoi
        );
    }

    public List<Creneau> listerCreneauxProchains(
            long utilisateurId,
            LocalDateTime maintenant) {

        LocalDate fin = maintenant.toLocalDate().plusDays(1);

        return depotCreneaux
                .listerParPeriode(
                        utilisateurId,
                        maintenant.toLocalDate(),
                        fin)
                .stream()
                .filter(creneau ->
                        creneau.debut().isAfter(maintenant))
                .toList();
    }
}
