package timepilot.model;

import java.time.LocalDate;
import java.util.*;

public class Planning {
    private final LocalDate dateDebut;
    private final LocalDate dateFin;
    // Jours ordonnés via TreeMap
    private final TreeMap<LocalDate, List<Creneau>> creneaux;
    private final List<Alerte> alertes;

    public Planning(LocalDate dateDebut, LocalDate dateFin) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.creneaux = new TreeMap<>();
        this.alertes = new ArrayList<>();
    }

    public void ajouterCreneau(Creneau c) {
        creneaux.computeIfAbsent(c.getDate(), d -> new ArrayList<>()).add(c);
       
        creneaux.get(c.getDate()).sort(Comparator.comparing(Creneau::getHeureDebut));
    }

    
    public Optional<Creneau> trouverChevauchement(Creneau nouveau) {
        List<Creneau> duJour = creneaux.get(nouveau.getDate());
        if (duJour == null) return Optional.empty();

        return duJour.stream()
                .filter(existant -> existant.getId() != nouveau.getId())
                .filter(existant -> existant.chevauche(nouveau))
                .findFirst();
    }

    public List<Alerte> getAlertes() { return alertes; }
    public void ajouterAlerte(Alerte alerte) { this.alertes.add(alerte); }
    public TreeMap<LocalDate, List<Creneau>> getCreneaux() { return creneaux; }
}