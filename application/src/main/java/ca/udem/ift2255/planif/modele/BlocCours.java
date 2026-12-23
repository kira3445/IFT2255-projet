package ca.udem.ift2255.planif.modele;

/**
 * Un bloc du programme avec ses crédits min. et max. (B2, composant ContrainteService).
 */
public class BlocCours {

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
}
