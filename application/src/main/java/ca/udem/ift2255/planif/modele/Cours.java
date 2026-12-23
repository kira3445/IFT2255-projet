package ca.udem.ift2255.planif.modele;

import java.util.List;

/**
 * Un cours du catalogue (B2). Les données viennent de l'API Planifium via RepertoireClient.
 * Composant B1 : OffreService.
 * La charge suit la règle de 45 h de travail par crédit (3 crédits = 9 h/sem sur 15 semaines).
 */
public record Cours(String code, String titre, int credits, List<String> prealables, String description) {

    public int heuresParSemaine() { return credits * 3; }

    public String prealablesTexte() { return prealables.isEmpty() ? "Aucun" : String.join(", ", prealables); }
}
