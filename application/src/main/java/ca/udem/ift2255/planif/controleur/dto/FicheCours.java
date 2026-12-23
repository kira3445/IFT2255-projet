package ca.udem.ift2255.planif.controleur.dto;

import java.util.List;

/**
 * La fiche d'un cours : informations, préalables, horaires et source des données.
 * « source » vaut « Planifium » ou « copie », et « perimee » signale une copie de plus de 24 h.
 */
public record FicheCours(String code, String titre, int credits, String description,
                         List<String> prealables, List<SectionHoraire> horaires,
                         String source, String dateCopie, boolean perimee) {
}
