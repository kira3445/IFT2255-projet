package ca.udem.ift2255.planif.controleur.dto;

import java.util.List;

/** Résultat d'une recherche de cours, avec l'origine des données. */
public record ResultatRecherche(List<CoursResume> cours, String source,
                                String dateCopie, boolean perimee) {
}
