package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.modele.EtatVerification;

import java.util.ArrayList;
import java.util.List;

/**
 * Ensemble des constats produits avant une décision (demande ou retrait).
 * Reprise du prototype de la phase 1, enrichie de l'état NON_VERIFIE (B2, T03).
 */
public class ResultatVerification {

    private final List<Constat> constats = new ArrayList<>();
    private boolean nonVerifie = false;

    public void ajouter(Constat c) { constats.add(c); }

    public void fusionner(ResultatVerification autre) {
        constats.addAll(autre.constats);
        nonVerifie = nonVerifie || autre.nonVerifie;
    }

    public List<Constat> constats() { return List.copyOf(constats); }

    public boolean estBloque() { return constats.stream().anyMatch(c -> c.gravite() == Gravite.BLOQUANT); }

    /** Alias de B2 : vrai si au moins un constat bloquant. */
    public boolean estBloquant() { return estBloque(); }

    public boolean aAvertissements() {
        return constats.stream().anyMatch(c -> c.gravite() == Gravite.AVERTISSEMENT);
    }

    public boolean estVide() { return constats.isEmpty() && !nonVerifie; }

    /** Marque un résultat « non vérifié » (préalables absents des données, T03). */
    public void marquerNonVerifie(String message) {
        nonVerifie = true;
        constats.add(new Constat(Gravite.AVERTISSEMENT, message, null));
    }

    /** État global (B2) dérivé des constats. */
    public EtatVerification etat() {
        if (estBloque()) return EtatVerification.BLOQUANT;
        if (nonVerifie) return EtatVerification.NON_VERIFIE;
        if (aAvertissements()) return EtatVerification.AVERTISSEMENT;
        return EtatVerification.VALIDE;
    }

    /** Alias de B2 : ajoute un message avec l'état associé. */
    public void ajouterMessage(String message, EtatVerification etat) {
        if (etat == EtatVerification.BLOQUANT) {
            constats.add(new Constat(Gravite.BLOQUANT, message, null));
        } else if (etat == EtatVerification.NON_VERIFIE) {
            marquerNonVerifie(message);
        } else {
            constats.add(new Constat(Gravite.AVERTISSEMENT, message, null));
        }
    }
}
