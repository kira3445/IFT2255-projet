package ca.udem.ift2255.planif.modele;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Une section d'un cours pendant une session : horaire, places et type d'activité.
 * Composant B1 : OffreService. Données lues dans l'API Planifium.
 */
public class Section {

    private final String id;
    private final Cours cours;
    private final String session;          // code de session, ex. « A26 »
    private final DayOfWeek jour;
    private final LocalTime heureDebut;
    private final LocalTime heureFin;
    private final String typeActivite;     // « C » (cours), « TP », « L »…
    private final String local;
    private final int places;
    private final int inscrits;

    public Section(String id, Cours cours, String session, DayOfWeek jour,
                   LocalTime heureDebut, LocalTime heureFin, String typeActivite,
                   String local, int places, int inscrits) {
        this.id = id;
        this.cours = cours;
        this.session = session;
        this.jour = jour;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.typeActivite = typeActivite;
        this.local = local;
        this.places = places;
        this.inscrits = inscrits;
    }

    public String getId() { return id; }
    public Cours getCours() { return cours; }
    public String getSession() { return session; }
    public DayOfWeek getJour() { return jour; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public LocalTime getHeureFin() { return heureFin; }
    public String getTypeActivite() { return typeActivite; }
    public String getLocal() { return local; }
    public int getPlaces() { return places; }
    public int getInscrits() { return inscrits; }

    public int placesRestantes() { return Math.max(0, places - inscrits); }

    public boolean estComplete() { return placesRestantes() == 0; }

    public boolean chevauche(Section autre) {
        if (autre == null || jour != autre.jour) return false;
        return heureDebut.isBefore(autre.heureFin) && autre.heureDebut.isBefore(heureFin);
    }

    public Creneau creneau() { return new Creneau(jour, heureDebut, heureFin); }
}
