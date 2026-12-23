package ca.udem.ift2255.planif.client;

import ca.udem.ift2255.planif.modele.Cours;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Résultat de l'obtention du catalogue : les cours, la date de la copie le cas échéant,
 * et la mention « donnée périmée » quand la copie a plus de 24 h (E12, H2).
 */
public record Catalogue(List<Cours> cours, LocalDateTime dateCopie,
                        boolean perimee, boolean provientCopie) {
}
