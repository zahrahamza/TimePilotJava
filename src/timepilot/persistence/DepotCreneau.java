package timepilot.persistence;

import timepilot.model.Creneau;
import java.time.LocalDate;
import java.util.List;

public interface DepotCreneau extends Depot<Creneau> {
    List<Creneau> listerParPeriode(long utilisateurId, LocalDate debut, LocalDate fin);
    List<Creneau> listerParTache(long tacheId);
    void supprimerParTache(long tacheId);
}