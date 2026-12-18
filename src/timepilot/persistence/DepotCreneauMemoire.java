package timepilot.persistence;
import timepilot.model.Creneau;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class DepotCreneauMemoire implements DepotCreneau {

    private final List<Creneau> creneaux = new ArrayList<>();

    @Override
    public void enregistrer(Creneau creneau) {
        creneaux.removeIf(c -> c.getId() == creneau.getId());
        creneaux.add(creneau);
    }

    @Override
    public Optional<Creneau> trouverParId(long id) {
        return creneaux.stream()
                .filter(creneau -> creneau.getId() == id)
                .findFirst();
    }

    @Override
    public List<Creneau> listerTous() {
        return new ArrayList<>(creneaux);
    }

    @Override
    public List<Creneau> filtrer(Predicate<Creneau> critere) {
        return creneaux.stream()
                .filter(critere)
                .toList();
    }

    @Override
    public List<Creneau> listerParPeriode(
            long utilisateurId,
            LocalDate debut,
            LocalDate fin) {

        return creneaux.stream()
                .filter(creneau ->
                        creneau.getUtilisateurId() == utilisateurId)
                .filter(creneau ->
                        !creneau.getDate().isBefore(debut))
                .filter(creneau ->
                        !creneau.getDate().isAfter(fin))
                .toList();
    }

    @Override
    public List<Creneau> listerParTache(long tacheId) {
        return creneaux.stream()
                .filter(creneau -> creneau.getTacheId() == tacheId)
                .toList();
    }

    @Override
    public void supprimerParTache(long tacheId) {
        creneaux.removeIf(
                creneau -> creneau.getTacheId() == tacheId);
    }
}
