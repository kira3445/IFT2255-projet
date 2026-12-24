package ca.udem.ift2255.planif.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Exigences officielles d'un programme : plafond de crédits, seuil de temps plein et blocs.
 * Composant B1 : ContrainteService. Relu dans l'API Planifium, jamais modifiable par l'étudiant.
 */
public class Programme {

    private final String code;
    private final String nom;
    private final int plafondCredits;
    private final int seuilTempsPlein;
    private final List<BlocCours> blocs = new ArrayList<>();

    public Programme(String code, String nom, int plafondCredits, int seuilTempsPlein) {
        this.code = code;
        this.nom = nom;
        this.plafondCredits = plafondCredits;
        this.seuilTempsPlein = seuilTempsPlein;
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }
    public int getPlafondCredits() { return plafondCredits; }
    public int getSeuilTempsPlein() { return seuilTempsPlein; }

    public void ajouterBloc(BlocCours bloc) { blocs.add(bloc); }

    public List<BlocCours> getBlocs() { return Collections.unmodifiableList(blocs); }
}
