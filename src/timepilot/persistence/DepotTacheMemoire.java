package timepilot.persistence;

import timepilot.model.Tache;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class DepotTacheMemoire implements DepotTache {

    private final List<Tache> taches = new ArrayList<>();

    @Override
    public void enregistrer(Tache tache) {
        supprimer(tache.getId());
        taches.add(tache);
    }

    @Override
    public Optional<Tache> trouverParId(long id) {
        return taches.stream()
                .filter(tache -> tache.getId() == id)
                .findFirst();
    }

    @Override
    public List<Tache> listerTous() {
        return new ArrayList<>(taches);
    }

    @Override
    public List<Tache> filtrer(Predicate<Tache> critere) {
        return taches.stream()
                .filter(critere)
                .toList();
    }

    @Override
    public List<Tache> listerParUtilisateur(long utilisateurId) {
        return taches.stream()
                .filter(tache ->
                        tache.getUtilisateurId() == utilisateurId)
                .toList();
    }

    @Override
    public void supprimer(long id) {
        taches.removeIf(tache -> tache.getId() == id);
    }
}
