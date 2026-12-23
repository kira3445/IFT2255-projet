package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.modele.Cours;

/**
 * Charge hebdomadaire d'un cours (B3, T20) : 45 h de travail par crédit,
 * réparties sur 15 semaines, soit 3 h/sem par crédit (3 crédits = 9 h/sem).
 */
public class CalculateurCharge {

    public static final int SEMAINES_PAR_SESSION = 15;
    public static final int HEURES_PAR_CREDIT = 45;

    public int calculerCharge(Cours cours) {
        return cours.credits() * (HEURES_PAR_CREDIT / SEMAINES_PAR_SESSION);
    }
}
