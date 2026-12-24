package ca.udem.ift2255.planif.modele;

/**
 * Une offre d'encadrement (projet, laboratoire ou stage) publiée par un encadrant (B2, OffreService).
 * « persistant » : conservé sur le serveur par DepotDonnees.
 */
public class OffreEncadrement {

    private final int id;
    private final String titre;
    private final int credits;
    private final int places;
    private final int demandesAcceptees;

    public OffreEncadrement(int id, String titre, int credits, int places, int demandesAcceptees) {
        this.id = id;
        this.titre = titre;
        this.credits = credits;
        this.places = places;
        this.demandesAcceptees = demandesAcceptees;
    }

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public int getCredits() { return credits; }
    public int getPlaces() { return places; }
    public int getDemandesAcceptees() { return demandesAcceptees; }

    public boolean estComplete() { return demandesAcceptees >= places; }
}
