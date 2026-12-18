package timepilot.persistence;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import timepilot.model.Categorie;
import timepilot.model.Creneau;
import timepilot.model.Dependance;
import timepilot.model.Disponibilite;
import timepilot.model.Tache;

public class DonneesSauvegarde implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Categorie> categories;
    private final List<Tache> taches;
    private final List<Dependance> dependances;
    private final List<Disponibilite> horaires;
    private final List<Creneau> creneaux;

    public DonneesSauvegarde(
            List<Categorie> categories,
            List<Tache> taches,
            List<Dependance> dependances,
            List<Disponibilite> horaires,
            List<Creneau> creneaux) {

        this.categories = categories == null
                ? new ArrayList<>()
                : new ArrayList<>(categories);

        this.taches = taches == null
                ? new ArrayList<>()
                : new ArrayList<>(taches);

        this.dependances = dependances == null
                ? new ArrayList<>()
                : new ArrayList<>(dependances);

        this.horaires = horaires == null
                ? new ArrayList<>()
                : new ArrayList<>(horaires);

        this.creneaux = creneaux == null
                ? new ArrayList<>()
                : new ArrayList<>(creneaux);
    }

    public List<Categorie> getCategories() {
        return categories;
    }

    public List<Tache> getTaches() {
        return taches;
    }

    public List<Dependance> getDependances() {
        return dependances;
    }

    public List<Disponibilite> getHoraires() {
        return horaires;
    }

    public List<Creneau> getCreneaux() {
        return creneaux;
    }
}
