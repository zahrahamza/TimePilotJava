package timepilot.persistence;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Interface générique utilisant l'interface fonctionnelle standard java.util.function.Predicate
 */
public interface Depot<T> {
    void enregistrer(T entite);
    Optional<T> trouverParId(long id);
    List<T> listerTous();
    
    // Utilisation d'une interface fonctionnelle prédéfinie (Predicate)
    List<T> filtrer(Predicate<T> critere);
}