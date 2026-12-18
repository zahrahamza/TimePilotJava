package timepilot.model;

import timepilot.exception.ValidationException;

public class Utilisateur {

    private final long id;
    private String nom;
    private String email;
    private String motDePasseHash;

    public Utilisateur(long id, String nom, String email , String motDePasseHash)
            throws ValidationException {
        this.id = id;
        this.nom = nom == null ? "" : nom.trim();
        this.email = email == null ? "" : email.trim();
        this.motDePasseHash = motDePasseHash == null ? "" : motDePasseHash.trim();

        valider();
    }

    public void valider() throws ValidationException {
        if (nom.isBlank() || nom.length() > 100) {
            throw new ValidationException(
                    "Le nom doit contenir entre 1 et 100 caractères.");
        }

        if (email.isBlank() || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ValidationException("L'adresse e-mail est invalide.");
        }
        if (motDePasseHash.isBlank()) {
            throw new ValidationException("Le mot de passe doit être défini.");
        }

    }

    public long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }
    
    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setNom(String nom) throws ValidationException {
        this.nom = nom == null ? "" : nom.trim();
        valider();
    }

    public void setEmail(String email) throws ValidationException {
        this.email = email == null ? "" : email.trim();
        valider();
    }
    
    public void changerMotDePasseHash(String nouveauHash)
            throws ValidationException {
        this.motDePasseHash = nouveauHash == null ? "" : nouveauHash.trim();
        valider();
    }
}
