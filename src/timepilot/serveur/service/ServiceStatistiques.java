package timepilot.serveur.service;

import timepilot.model.*;
import timepilot.persistence.DepotCreneau;
import timepilot.persistence.DepotTache;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ServiceStatistiques {
    private final DepotTache depotTache;
    private final DepotCreneau depotCreneau;

    public ServiceStatistiques(DepotTache depotTache, DepotCreneau depotCreneau) {
        this.depotTache = depotTache;
        this.depotCreneau = depotCreneau;
    }

    public List<StatistiquesCategorie> calculer(long utilisateurId, LocalDate aujourdhui) {
        List<Tache> taches = depotTache.listerParUtilisateur(utilisateurId);

        // Groupement des tâches par catégorie via groupingBy et Stream API
        Map<Long, List<Tache>> parCategorie = taches.stream()
                .collect(Collectors.groupingBy(Tache::getCategorieId));

        List<StatistiquesCategorie> resultats = new ArrayList<>();

        parCategorie.forEach((catId, tachesCat) -> {
            int nbTotal = tachesCat.size();
            
            // Comptage avec Predicate en lambda
            long nbTerminees = tachesCat.stream()
                    .filter(t -> t.getEtat() == Statut.TERMINEE)
                    .count();

            long nbEnRetard = tachesCat.stream()
                    .filter(t -> t.estEnRetard(aujourdhui))
                    .count();

            // Calcul du temps planifié via les créneaux
            int tempsPlanifie = tachesCat.stream()
                    .mapToInt(t -> depotCreneau.listerParTache(t.getId()).stream()
                            .mapToInt(Creneau::getDureeMin).sum())
                    .sum();

            int tauxRespect = nbTerminees > 0 
                    ? (int) Math.round(((double)(nbTerminees - nbEnRetard) / nbTerminees) * 100.0) 
                    : 100;

            resultats.add(new StatistiquesCategorie(
                    catId,
                    "Catégorie " + catId,
                    nbTotal,
                    (int) nbTerminees,
                    (int) nbEnRetard,
                    tempsPlanifie,
                    0, // temps réalisé calculé dynamiquement
                    Math.max(0, tauxRespect),
                    0.0
            ));
        });

        return resultats;
    }
}