package timepilot.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import timepilot.model.Sauvegarde;

public class GestionnaireSauvegardes {

    private final Path dossier;

    public GestionnaireSauvegardes(Path dossier) throws IOException {
        if (dossier == null) {
            throw new IllegalArgumentException(
                    "Le dossier de sauvegarde est obligatoire.");
        }

        this.dossier = Files.createDirectories(dossier);
    }

    public Sauvegarde creer(
            String identifiant,
            DonneesSauvegarde donnees)
            throws IOException {

        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est obligatoire.");
        }

        if (donnees == null) {
            throw new IllegalArgumentException(
                    "Les données sont obligatoires.");
        }

        Path dossierUtilisateur =
                Files.createDirectories(dossier.resolve(identifiant));

        String horodatage =
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern(
                                "yyyyMMdd_HHmmss_SSS"));

        String nomFichier = "sauvegarde_" + horodatage + ".bin";
        Path fichier = dossierUtilisateur.resolve(nomFichier);

        try (ObjectOutputStream sortie =
                     new ObjectOutputStream(
                             new FileOutputStream(
                                     fichier.toFile()))) {

            sortie.writeObject(donnees);
            sortie.flush();
        }

        return new Sauvegarde(
                identifiant,
                fichier.getFileName().toString(),
                LocalDateTime.now());
    }

    public List<Sauvegarde> lister(String identifiant)
            throws IOException {

        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est obligatoire.");
        }

        Path dossierUtilisateur = dossier.resolve(identifiant);

        if (!Files.exists(dossierUtilisateur)) {
            return new ArrayList<>();
        }

        List<Sauvegarde> sauvegardes = new ArrayList<>();

        try (var fichiers = Files.list(dossierUtilisateur)) {
            fichiers
                    .filter(Files::isRegularFile)
                    .filter(f -> f.getFileName().toString()
                            .endsWith(".bin"))
                    .forEach(f -> sauvegardes.add(
                            new Sauvegarde(
                                    identifiant,
                                    f.getFileName().toString(),
                                    recupererDateCreation(f))));
        }

        sauvegardes.sort((a, b) ->
                b.getDateCreation().compareTo(a.getDateCreation()));

        return sauvegardes;
    }

    public DonneesSauvegarde lire(
            String identifiant,
            Sauvegarde sauvegarde)
            throws IOException, ClassNotFoundException {

        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est obligatoire.");
        }

        if (sauvegarde == null) {
            throw new IllegalArgumentException(
                    "La sauvegarde est obligatoire.");
        }

        if (!identifiant.equals(
                sauvegarde.getIdentifiantUtilisateur())) {
            throw new IllegalArgumentException(
                    "Cette sauvegarde appartient à un autre utilisateur.");
        }

        Path fichier = dossier
                .resolve(identifiant)
                .resolve(sauvegarde.getNomFichier());

        if (!Files.exists(fichier)) {
            throw new IOException(
                    "Le fichier de sauvegarde est introuvable.");
        }

        try (ObjectInputStream entree =
                     new ObjectInputStream(
                             new FileInputStream(
                                     fichier.toFile()))) {

            Object objet = entree.readObject();

            if (!(objet instanceof DonneesSauvegarde)) {
                throw new IOException(
                        "Le fichier ne contient pas des données TimePilot.");
            }

            return (DonneesSauvegarde) objet;
        }
    }

    private LocalDateTime recupererDateCreation(Path fichier) {
        try {
            return Files.getLastModifiedTime(fichier).toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDateTime();
        } catch (IOException e) {
            return LocalDateTime.now();
        }
    }
}
