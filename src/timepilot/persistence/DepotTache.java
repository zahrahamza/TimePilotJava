package timepilot.persistence;

import timepilot.model.Tache;
import java.util.List;

public interface DepotTache extends Depot<Tache> {
    List<Tache> listerParUtilisateur(long utilisateurId);
    void supprimer(long id);
}