package timepilot.model;
import java.io.Serializable;
import timepilot.exception.ValidationException;

public class Categorie implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private long utilisateurId;
    private String nom;
    private String couleur;
    private boolean parDefaut;

    public Categorie(long id, long utilisateurId, String nom,
                     String couleur, boolean parDefaut)
            throws ValidationException {

        this.id = id;
        this.utilisateurId = utilisateurId;
        this.nom = nom;
        this.couleur = (couleur == null || couleur.isBlank())
                ? "#2E75B6" : couleur;
        this.parDefaut = parDefaut;

        valider();
    }

    public void valider() throws ValidationException {
        if (nom == null || nom.trim().isEmpty()
                || nom.trim().length() > 30) {
            throw new ValidationException(
                    "Le nom de catégorie doit comporter entre 1 et 30 caractères.");
        }
    }

    public boolean peutEtreSupprimee() {
        return !parDefaut;
    }

    public long getId() {
        return id;
    }

    public long getUtilisateurId() {
        return utilisateurId;
    }

    public String getNom() {
        return nom;
    }

    public String getCouleur() {
        return couleur;
    }

    public boolean isParDefaut() {
        return parDefaut;
    }
}