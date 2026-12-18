package timepilot.planning;

import timepilot.exception.DependanceCirculaireException;



import java.util.*;
import java.util.function.Predicate;

public class GrapheDependances {
    // Tâche -> ensemble de ses prérequis
    private final Map<Long, Set<Long>> prerequis = new HashMap<>();

    public synchronized void ajouter(long tacheId, long prerequisId) throws DependanceCirculaireException {
        if (tacheId == prerequisId) {
            throw new DependanceCirculaireException(tacheId + " -> " + prerequisId);
        }

        // Test cycle
        Queue<Long> file = new ArrayDeque<>();
        file.add(prerequisId);
        Set<Long> visites = new HashSet<>();

        while (!file.isEmpty()) {
            Long courant = file.poll();
            if (courant.equals(tacheId)) {
                throw new DependanceCirculaireException(tacheId + " -> ... -> " + prerequisId);
            }
            if (visites.add(courant)) {
                file.addAll(prerequis.getOrDefault(courant, Collections.emptySet()));
            }
        }

        prerequis.computeIfAbsent(tacheId, k -> new HashSet<>()).add(prerequisId);
    }

    public Set<Long> getPrerequis(long tacheId) {
        return prerequis.getOrDefault(tacheId, Collections.emptySet());
    }

   
    public boolean verifierPrerequis(long tacheId, Predicate<Long> condition) {
        return getPrerequis(tacheId).stream().allMatch(condition);
    }
}