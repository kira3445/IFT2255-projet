package ca.udem.ift2255.planif.modele;

/**
 * État d'une vérification (B2, composant ContrainteService).
 * L'API ne donne pas toujours les préalables d'un cours : dans ce cas l'état est NON_VERIFIE.
 */
public enum EtatVerification {
    VALIDE,
    AVERTISSEMENT,
    BLOQUANT,
    NON_VERIFIE
}
