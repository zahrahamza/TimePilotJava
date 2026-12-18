package timepilot.model;

public record Alerte(TypeAlerte type, long tacheId, int valeur, String explication) {
    public static Alerte retardProbable(long tacheId, int jours, String fin) {
    	  return new Alerte(TypeAlerte.RETARD_PROBABLE, tacheId, jours,
                  "Retard probable : dépassement de " + jours + " jours (fin le " + fin + ")");
      }

      public static Alerte prerequisNonPlanifie(long tacheId, String nomPrerequis) {
          return new Alerte(TypeAlerte.PREREQUIS_NON_PLANIFIE, tacheId, 0,
                  "Le prérequis '" + nomPrerequis + "' n'a aucun créneau planifié.");
      }
    }


