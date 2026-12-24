package ca.udem.ift2255.planif.client;

import java.time.LocalDateTime;

/**
 * Origine des données renvoyées : l'API Planifium en direct, ou la copie datée
 * (avec sa date et la mention « donnée périmée » si elle a plus de 24 h).
 */
public record SourceDonnees(boolean provientCopie, LocalDateTime dateCopie, boolean perimee) {

    public String libelle() { return provientCopie ? "copie" : "Planifium"; }

    public static SourceDonnees planifium() { return new SourceDonnees(false, LocalDateTime.now(), false); }
}
