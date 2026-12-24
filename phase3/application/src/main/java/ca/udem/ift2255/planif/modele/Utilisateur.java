package ca.udem.ift2255.planif.modele;

/**
 * Ce que l'étudiant et l'encadrant ont en commun (composant B1 : ProfilService).
 */
public abstract class Utilisateur {

    private final int id;
    private final String nom;
    private final String courriel;

    protected Utilisateur(int id, String nom, String courriel) {
        this.id = id;
        this.nom = nom;
        this.courriel = courriel;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getCourriel() { return courriel; }
}
