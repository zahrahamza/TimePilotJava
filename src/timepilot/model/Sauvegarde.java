package timepilot.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Sauvegarde implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String identifiantUtilisateur;
    private final String nomFichier;
    private final LocalDateTime dateCreation;

    public Sauvegarde(
            String identifiantUtilisateur,
            String nomFichier,
            LocalDateTime dateCreation) {

        if (identifiantUtilisateur == null
                || identifiantUtilisateur.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est obligatoire.");
        }

        if (nomFichier == null || nomFichier.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du fichier est obligatoire.");
        }

        if (dateCreation == null) {
            throw new IllegalArgumentException(
                    "La date de création est obligatoire.");
        }

        this.identifiantUtilisateur = identifiantUtilisateur;
        this.nomFichier = nomFichier;
        this.dateCreation = dateCreation;
    }

    public String getIdentifiantUtilisateur() {
        return identifiantUtilisateur;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
