package ca.udem.ift2255.planif.modele;

import java.util.List;

/**
 * Un bloc du programme avec ses crédits min. et max. (B2, composant ContrainteService).
 */
public class BlocCours {

    private List<String> codes = List.of();

    private final String nom;
    private final int creditsMin;
    private final int creditsMax;

    public BlocCours(String nom, int creditsMin, int creditsMax) {
        this.nom = nom;
        this.creditsMin = creditsMin;
        this.creditsMax = creditsMax;
    }

    public String getNom() { return nom; }
    public int getCreditsMin() { return creditsMin; }
    public int getCreditsMax() { return creditsMax; }

    public BlocCours(String nom, int creditsMin, int creditsMax, List<String> codes) {
        this(nom, creditsMin, creditsMax);
        this.codes = List.copyOf(codes);
    }

    public List<String> getCodes() { return codes; }

    public boolean contient(String codeCours) { return codes.contains(codeCours); }
}
