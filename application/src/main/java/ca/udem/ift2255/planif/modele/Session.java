package ca.udem.ift2255.planif.modele;

import java.time.LocalDate;

/**
 * Une session (trimestre) et ses dates limites. Fournies par CalendrierClient (B1).
 */
public record Session(String code, LocalDate dateLimiteModification, LocalDate dateLimiteAbandon) {
}
