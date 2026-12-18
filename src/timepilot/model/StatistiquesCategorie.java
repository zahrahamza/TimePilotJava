package timepilot.model;

public record StatistiquesCategorie(Long categorieId,
	    String nomCategorie,
	    int nbTaches,
	    int nbTerminees,
	    int nbEnRetard,
	    int tempsPlanifieMin,
	    int tempsRealiseMin,
	    int tauxRespectEcheancesPct,
	    double retardMoyenJours) {

}
